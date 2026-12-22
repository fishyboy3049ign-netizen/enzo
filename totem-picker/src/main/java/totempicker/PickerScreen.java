package totempicker;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PickerScreen extends Screen {
    private static final int CELL = 24;
    private static int page = 0;

    private record Icon(ItemStack stack, int x, int y) {}

    private final List<Icon> icons = new ArrayList<>();

    public PickerScreen() {
        super(Component.literal("Totem Picker"));
    }

    @Override
    protected void init() {
        icons.clear();
        int columns = Math.max(1, Math.min(12, (width - 20) / CELL));
        int rows = Math.max(1, (height - 66) / CELL);
        int perPage = columns * rows;
        int pages = (TotemPicker.TOTEMS.size() + perPage - 1) / perPage;
        page = Math.max(0, Math.min(page, pages - 1));
        int left = (width - columns * CELL) / 2;

        for (int i = 0; i < perPage && page * perPage + i < TotemPicker.TOTEMS.size(); i++) {
            TotemPicker.Totem totem = TotemPicker.TOTEMS.get(page * perPage + i);
            int x = left + (i % columns) * CELL;
            int y = 34 + (i / columns) * CELL;
            Button button = Button.builder(Component.empty(), b -> pick(totem.id()))
                    .bounds(x, y, 22, 22).build();
            button.setTooltip(Tooltip.create(Component.literal(totem.name())));
            addRenderableWidget(button);

            ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
            stack.set(DataComponents.ITEM_MODEL, TotemPicker.model(totem.id()));
            icons.add(new Icon(stack, x + 3, y + 3));
        }

        int bottom = height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1, pages))
                .bounds(width / 2 - 90, bottom, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Normal totem"), b -> pick(""))
                .bounds(width / 2 - 60, bottom, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1, pages))
                .bounds(width / 2 + 70, bottom, 20, 20).build());
    }

    private void turn(int step, int pages) {
        page = Math.floorMod(page + step, pages);
        rebuildWidgets();
    }

    private void pick(String id) {
        TotemPicker.select(id);
        onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        for (Icon icon : icons) graphics.fakeItem(icon.stack(), icon.x(), icon.y());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
