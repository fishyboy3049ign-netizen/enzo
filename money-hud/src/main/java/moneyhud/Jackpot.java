package moneyhud;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The $10M+ show. Lots of movement, but no full-screen flashing. */
public final class Jackpot {
    public static final long LENGTH = 8000;
    private static final List<ItemStack> TOTEMS = new ArrayList<>();

    private Jackpot() {}

    private static int alpha(double a, int color) {
        return (int) (255 * Math.max(0, Math.min(1, a))) << 24 | color & 0xFFFFFF;
    }

    private static void totems() {
        if (!TOTEMS.isEmpty()) return;
        for (int i = 0; i < Totems.TOTEMS.size(); i += 4) {
            ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
            stack.set(DataComponents.ITEM_MODEL, Totems.model(Totems.TOTEMS.get(i).id()));
            TOTEMS.add(stack);
        }
    }

    /** Drawn behind the payment banner. */
    public static void back(GuiGraphicsExtractor g, int width, int height, double t, long seed) {
        double fade = Math.min(1, Math.min(t * 3, (LENGTH / 1000.0 - t) * 1.5));
        int cx = width / 2;
        int cy = height / 2;
        double reach = Math.hypot(cx, cy);

        // slowly turning rainbow light rays
        for (int ray = 0; ray < 16; ray++) {
            double angle = ray * Math.PI / 8 + t * 0.35;
            int color = alpha(fade * 0.22, Fx.rainbow(ray / 16.0));
            for (double d = 20; d < reach; d += 7) {
                int size = 2 + (int) (d / 22);
                int x = cx + (int) (Math.cos(angle) * d) - size / 2;
                int y = cy + (int) (Math.sin(angle) * d) - size / 2;
                g.fill(x, y, x + size, y + size, color);
            }
        }

        // shockwave rings
        for (int ring = 0; ring < 9; ring++) {
            double age = t - ring * 0.7;
            if (age < 0 || age > 1.4) continue;
            double radius = age / 1.4 * reach;
            int color = alpha(fade * (1 - age / 1.4), Fx.rainbow(ring / 9.0));
            for (int p = 0; p < 90; p++) {
                double angle = p * Math.PI / 45;
                int x = cx + (int) (Math.cos(angle) * radius);
                int y = cy + (int) (Math.sin(angle) * radius);
                g.fill(x, y, x + 3, y + 3, color);
            }
        }

        // two spiral galaxies of sparks
        for (int i = 0; i < 160; i++) {
            double d = (i * 2.3 + t * 60) % reach;
            double angle = i * 0.39 + t * 1.6 * (i % 2 == 0 ? 1 : -1);
            int x = cx + (int) (Math.cos(angle) * d);
            int y = cy + (int) (Math.sin(angle) * d * 0.7);
            g.fill(x, y, x + 2, y + 2, alpha(fade, Fx.rainbow(i / 40.0)));
        }
    }

    /** Drawn in front of the payment banner, mostly around the sides so the amount stays readable. */
    public static void front(GuiGraphicsExtractor g, Font font, int width, int height, double t, long seed) {
        totems();
        Random random = new Random(seed);
        double fade = Math.max(0, Math.min(1, (LENGTH / 1000.0 - t) * 1.5));

        // fireworks, one after another
        for (int burst = 0; burst < 30; burst++) {
            int x = random.nextInt(Math.max(1, width));
            int y = 20 + random.nextInt(Math.max(1, height - 60));
            double age = t - burst * 0.23;
            if (age < 0 || age > 1.3) continue;
            double radius = (50 + burst % 4 * 18) * (1 - Math.pow(1 - age / 1.3, 3));
            int color = alpha((1 - age / 1.3) * fade, Fx.rainbow(burst / 11.0));
            for (int p = 0; p < 24; p++) {
                double angle = p * Math.PI / 12;
                for (int trail = 0; trail < 3; trail++) {
                    double r = radius * (1 - trail * 0.09);
                    int px = x + (int) (Math.cos(angle) * r);
                    int py = y + (int) (Math.sin(angle) * r + 30 * age * age);
                    g.fill(px, py, px + 3 - trail, py + 3 - trail, color);
                }
            }
        }

        if (fade < 0.05) return;

        // spinning gold coins
        for (int i = 0; i < 90; i++) {
            int x = random.nextInt(Math.max(1, width));
            int y = -random.nextInt(height * 2) + (int) (t * (110 + random.nextInt(130)));
            if (y < -10 || y > height) continue;
            int half = 1 + (int) (Math.abs(Math.sin(t * 5 + i)) * 5);
            g.fill(x - half, y, x + half, y + 10, alpha(fade, 0xC98A00));
            g.fill(x - half + 1, y + 1, x + half - 1, y + 9, alpha(fade, 0xFFD700));
        }

        // totem rain
        for (int i = 0; i < 48 && !TOTEMS.isEmpty(); i++) {
            int x = random.nextInt(Math.max(1, width));
            int y = -random.nextInt(height * 2) + (int) (t * (80 + random.nextInt(120)));
            float scale = 1.0f + random.nextFloat() * 1.6f;
            if (y < -40 || y > height) continue;
            g.pose().pushMatrix();
            g.pose().translate((float) (x + Math.sin(t * 3 + i) * 8), (float) y);
            g.pose().scale(scale);
            g.fakeItem(TOTEMS.get(i % TOTEMS.size()), 0, 0);
            g.pose().popMatrix();
        }

        // just a few fish swimming by
        int[] colors = {0xFF8C1A, 0x35C8FF, 0xFF5FA8, 0x7CE04A, 0xFFD23F};
        for (int i = 0; i < colors.length; i++) {
            boolean right = i % 2 == 0;
            int travel = (int) ((t - i * 0.9) * 110);
            if (travel < 0 || travel > width + 60) continue;
            int x = right ? travel - 30 : width + 30 - travel;
            int y = height * (2 + i * 3 % 5) / 8 + (int) (Math.sin(t * 4 + i) * 6);
            fish(g, x, y, right, alpha(fade, colors[i]), alpha(fade, 0x101010), (int) (t * 8 + i) % 2);
        }

        // bouncing rainbow JACKPOT
        String word = "JACKPOT!";
        int left = width / 2 - word.length() * 15;
        for (int i = 0; i < word.length(); i++) {
            int y = height - 62 - (int) (Math.abs(Math.sin(t * 5 - i * 0.45)) * 22);
            Fx.centered(g, font, word.substring(i, i + 1), left + i * 30 + 15, y, 4.5f, Fx.rainbow(i / 8.0));
        }
    }

    private static final String[] FISH = {
        "t.....bbbb....",
        "tt..bbbbbbbb..",
        "ttbbbbbbbbbeb.",
        "tbbbbbbbbbbbbb",
        "ttbbbbbbbbbbb.",
        "tt..bbbbbbbb..",
        "t.....bbbb....",
    };

    private static void fish(GuiGraphicsExtractor g, int x, int y, boolean right, int body, int eye, int wag) {
        for (int row = 0; row < FISH.length; row++) {
            for (int column = 0; column < FISH[row].length(); column++) {
                char c = FISH[row].charAt(column);
                if (c == '.') continue;
                int px = x + (right ? column : FISH[row].length() - 1 - column) * 2;
                int py = y + row * 2 + (column < 2 ? wag * 2 : 0);
                g.fill(px, py, px + 2, py + 2, c == 'e' ? eye : body);
            }
        }
    }
}
