package moneyhud;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small drawing helpers for the effects. */
public final class Fx {
    private Fx() {}

    public static int rainbow(double offset) {
        double t = (System.currentTimeMillis() % 3000) / 3000.0 + offset;
        return 0xFF000000 | java.awt.Color.HSBtoRGB((float) t, 0.75f, 1.0f) & 0xFFFFFF;
    }

    public static void border(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int i = 0; i < w; i += 4) {
            int end = Math.min(i + 4, w);
            g.fill(x + i, y, x + end, y + 1, rainbow(i / 300.0));
            g.fill(x + i, y + h - 1, x + end, y + h, rainbow(0.5 + i / 300.0));
        }
        g.fill(x, y, x + 1, y + h, rainbow(0));
        g.fill(x + w - 1, y, x + w, y + h, rainbow(0.5));
    }

    public static void centered(GuiGraphicsExtractor g, Font font, String text, int x, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(scale);
        g.text(font, text, -font.width(text) / 2, 0, color, true);
        g.pose().popMatrix();
    }
}
