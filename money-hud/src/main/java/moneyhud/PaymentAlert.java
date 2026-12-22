package moneyhud;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public final class PaymentAlert {
    public static final int[] MINIMUMS = {0, 10_000, 100_000, 1_000_000};
    public static final String[] TIER_NAMES = {"Small", "Medium", "Large", "Jackpot"};
    public static final int[] TEST_AMOUNTS = {50_000, 500_000, 5_000_000, 50_000_000};
    private static final int[] TIER_FROM = {0, 100_000, 1_000_000, 10_000_000};
    private static long length(Money.Payment payment) {
        return Settings.on("effects") && tier(payment.amount()) == 3 ? Jackpot.LENGTH : LENGTH;
    }

    private static int tier(double amount) {
        int tier = 0;
        while (tier < TIER_FROM.length - 1 && amount >= TIER_FROM[tier + 1]) tier++;
        return tier;
    }

    private static final SoundEvent CHIME = sound("chime");
    private static final SoundEvent JACKPOT = sound("jackpot");

    private static SoundEvent sound(String name) {
        return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("moneyhud", name));
    }

    private static final long LENGTH = 4000;
    private static final Deque<Money.Payment> WAITING = new ArrayDeque<>();
    private static Money.Payment current;
    private static long began;

    private PaymentAlert() {}

    public static void register() {
        ClientReceiveMessageEvents.GAME.register((Component message, boolean overlay) -> {
            if (overlay || !Settings.on("alerts") || !ProfitTracker.onDonut(Minecraft.getInstance())) return;
            Money.Payment payment = Money.payment(message.getString());
            if (payment != null && payment.amount() >= MINIMUMS[Settings.number("minimum") % MINIMUMS.length]) {
                if (WAITING.size() < 5) WAITING.add(payment);
            }
        });
    }

    public static void test(int tier) {
        WAITING.add(new Money.Payment("TestPlayer", TEST_AMOUNTS[tier]));
    }

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        long time = System.currentTimeMillis();
        if (current == null || time - began > length(current)) {
            current = WAITING.poll();
            if (current == null) return;
            began = time;
            if (Settings.on("sound")) {
                SoundEvent sound = tier(current.amount()) == 3 ? JACKPOT : CHIME;
                client.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F, 1.0F));
            }
        }
        long age = time - began;
        int width = g.guiWidth();
        int height = g.guiHeight();
        boolean effects = Settings.on("effects");

        int tier = tier(current.amount());
        long length = length(current);
        double seconds = age / 1000.0;
        if (effects && tier == 3) Jackpot.back(g, width, height, seconds, began);
        if (effects) effects(g, width, height, age, tier, length);

        // the banner drops in with a bounce, then leaves
        double in = Math.min(1, age / 450.0);
        double bounce = 1 + 2.7 * Math.pow(in - 1, 3) + 1.7 * Math.pow(in - 1, 2);
        double out = Math.max(0, (age - (length - 400)) / 400.0);
        int y = (int) (-70 + bounce * 108 - out * 150);
        int w = 220;
        int x = (width - w) / 2;
        g.fillGradient(x, y, x + w, y + 62, 0xF0302000, 0xF0100A00);
        Fx.border(g, x, y, w, 62);
        Fx.centered(g, client.font, "PAYMENT RECEIVED", width / 2, y + 7, 1.5f, Fx.rainbow(0));
        float pulse = effects ? 2.6f + (float) Math.sin(age / 110.0) * 0.2f : 2.6f;
        Fx.centered(g, client.font, "+" + Money.write(current.amount()), width / 2, y + 23, pulse, 0xFF55FF55);
        Fx.centered(g, client.font, "from " + current.from(), width / 2, y + 49, 1.0f, 0xFFFFFFFF);
        if (effects && tier == 3) Jackpot.front(g, client.font, width, height, seconds, began);
    }

    /** Bigger payments add more layers. Everything fades or moves smoothly, with no flashing. */
    private static void effects(GuiGraphicsExtractor g, int width, int height, long age, int tier, long length) {
        double seconds = age / 1000.0;
        float fade = (float) Math.max(0, Math.min(1, (length - age) / 600.0));
        Random random = new Random(began);

        // gold glow from the top and bottom
        int glow = (int) ((90 + 30 * tier) * fade);
        g.fillGradient(0, 0, width, height / 4, glow << 24 | 0xFFD700, 0x00FFD700);
        g.fillGradient(0, height - height / 4, width, height, 0x00FFD700, glow << 24 | 0xFFD700);

        // confetti
        for (int i = 0; i < 80 + 60 * tier; i++) {
            int x = random.nextInt(Math.max(1, width));
            int y = -random.nextInt(height) + (int) (seconds * (120 + random.nextInt(240)));
            int size = 2 + random.nextInt(4);
            if (y < 0 || y > height) continue;
            int sway = (int) (Math.sin(seconds * 5 + i) * 5);
            g.fill(x + sway, y, x + sway + size, y + size, Fx.rainbow(i / 90.0));
        }

        // fireworks near the sides and top
        for (int burst = 0; burst < 3 + 3 * tier; burst++) {
            int cx = width / 10 + random.nextInt(Math.max(1, width * 8 / 10));
            int cy = height / 8 + random.nextInt(Math.max(1, height / 2));
            double t = seconds - burst * 0.3;
            if (t < 0 || t > 1.2) continue;
            double radius = 70 * (1 - Math.pow(1 - t / 1.2, 3));
            int alpha = (int) (255 * (1 - t / 1.2));
            int color = alpha << 24 | Fx.rainbow(burst / 7.0) & 0xFFFFFF;
            for (int p = 0; p < 28; p++) {
                double angle = p * Math.PI * 2 / 28;
                int px = cx + (int) (Math.cos(angle) * radius);
                int py = cy + (int) (Math.sin(angle) * radius + 25 * t * t);
                g.fill(px, py, px + 3, py + 3, color);
            }
        }

        // money signs floating up both sides
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < 14 + 10 * tier; i++) {
            int edge = random.nextInt(Math.max(1, width / 4));
            int x = i % 2 == 0 ? edge : width - edge;
            int y = height + random.nextInt(height) - (int) (seconds * (90 + random.nextInt(90)));
            float scale = 1.0f + random.nextFloat() * 2.0f;
            if (y < -20 || y > height) continue;
            Fx.centered(g, font, "$", x, y, scale, 0xFF55FF55);
        }

        // medium and up: a rainbow frame around the screen
        if (tier >= 1) Fx.border(g, 2, 2, width - 4, height - 4);
        if (tier >= 2) Fx.border(g, 6, 6, width - 12, height - 12);
    }
}
