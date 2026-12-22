package totempicker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;

public class TotemPicker implements ClientModInitializer {
    public record Totem(String id, String name) {}

    public static final List<Totem> TOTEMS = new ArrayList<>();
    private static final Path SAVE = FabricLoader.getInstance().getConfigDir().resolve("totempicker.txt");
    private static String selected = "";

    @Override
    public void onInitializeClient() {
        loadList();
        try {
            if (Files.exists(SAVE)) selected = Files.readString(SAVE).trim();
        } catch (IOException ignored) {
        }

        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.totempicker.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new PickerScreen());
            }
            apply(client);
        });
    }

    private static void loadList() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                TotemPicker.class.getResourceAsStream("/totems.tsv"), StandardCharsets.UTF_8))) {
            in.lines().forEach(line -> {
                String[] p = line.split("\t");
                TOTEMS.add(new Totem(p[0], p[1]));
            });
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Identifier model(String id) {
        return id.isEmpty()
                ? Identifier.fromNamespaceAndPath("minecraft", "totem_of_undying")
                : Identifier.fromNamespaceAndPath("totempicker", id);
    }

    public static void select(String id) {
        selected = id;
        try {
            Files.writeString(SAVE, id);
        } catch (IOException ignored) {
        }
    }

    /** Changes only how totems in your own inventory look on your screen. */
    private static void apply(Minecraft client) {
        if (client.player == null) return;
        var inventory = client.player.getInventory();
        Identifier wanted = model(selected);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.TOTEM_OF_UNDYING) && !wanted.equals(stack.get(DataComponents.ITEM_MODEL))) {
                stack.set(DataComponents.ITEM_MODEL, wanted);
            }
        }
    }
}
