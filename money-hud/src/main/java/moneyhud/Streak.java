package moneyhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A win or loss streak (losses are stored as negative numbers) you count yourself with the menu buttons. Saved between games. */
public final class Streak {
    private static Integer previous;
    private static long changed;

    private Streak() {}

    public static void win() {
        set(Math.max(Settings.number("streak"), 0) + 1);
    }

    public static void loss() {
        set(Math.min(Settings.number("streak"), 0) - 1);
    }

    public static void undo() {
        if (previous != null) {
            Settings.set("streak", previous);
            previous = null;
        }
    }

    private static void set(int value) {
        previous = Settings.number("streak");
        changed = System.currentTimeMillis();
        Settings.set("streak", value);
        if (value > Settings.number("best")) Settings.set("best", value);
        if (-value > Settings.number("worst")) Settings.set("worst", -value);
    }

    public static void draw(GuiGraphicsExtractor g) {
        if (!Settings.on("streakPanel")) return;
        Minecraft client = Minecraft.getInstance();
        int streak = Settings.number("streak");
        int w = 92, x = g.guiWidth() - w - 6, y = 6;
        g.fillGradient(x, y, x + w, y + 56, 0xE0101020, 0xC0000000);
        if (streak >= 3 && Settings.on("effects")) Fx.border(g, x, y, w, 56);
        Fx.centered(g, client.font, streak < 0 ? "LOSS STREAK" : "WIN STREAK", x + w / 2, y + 4, 1.0f,
                streak < 0 ? 0xFFFF5555 : 0xFFFFD700);
        // the number pops when it changes
        float pop = Math.max(0, 1 - (System.currentTimeMillis() - changed) / 300f);
        Fx.centered(g, client.font, String.valueOf(Math.abs(streak)), x + w / 2, y + 15, 2.0f + pop,
                streak > 0 ? 0xFF55FF55 : streak < 0 ? 0xFFFF5555 : 0xFFFFFFFF);
        Fx.centered(g, client.font, "Best win " + Settings.number("best"), x + w / 2, y + 35, 1.0f, 0xFFBBBBBB);
        Fx.centered(g, client.font, "Worst loss " + Settings.number("worst"), x + w / 2, y + 45, 1.0f, 0xFFBBBBBB);
    }
}
