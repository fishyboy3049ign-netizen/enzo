package moneyhud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Profit = your money now minus your money when tracking started. Only reads the sidebar. */
public final class ProfitTracker {
    private record Popup(double change, long born) {}

    private static final List<Popup> POPUPS = new ArrayList<>();
    private static final List<Double> HISTORY = new ArrayList<>();
    private static long startTime;
    private static long lastSample;
    private static double shown;
    private static OptionalDouble start = OptionalDouble.empty();
    private static OptionalDouble now = OptionalDouble.empty();

    private ProfitTracker() {}

    public static void reset() {
        start = now;
        startTime = System.currentTimeMillis();
        shown = 0;
        POPUPS.clear();
        HISTORY.clear();
    }

    static boolean onDonut(Minecraft client) {
        var server = client.getCurrentServer();
        return server != null && server.ip.toLowerCase(Locale.ROOT).contains("donutsmp");
    }

    public static void tick(Minecraft client) {
        if (client.level == null || !onDonut(client)) return;
        Scoreboard board = client.level.getScoreboard();
        Objective sidebar = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (sidebar == null) return;
        for (PlayerScoreEntry entry : board.listPlayerScores(sidebar)) {
            PlayerTeam team = board.getPlayersTeam(entry.owner());
            Component line = PlayerTeam.formatNameForTeam(team, entry.ownerName());
            OptionalDouble money = Money.read(line.getString());
            if (money.isPresent()) {
                if (start.isEmpty()) {
                    start = money;
                    startTime = System.currentTimeMillis();
                } else if (now.isPresent() && money.getAsDouble() != now.getAsDouble()) {
                    POPUPS.add(new Popup(money.getAsDouble() - now.getAsDouble(), System.currentTimeMillis()));
                    if (POPUPS.size() > 4) POPUPS.remove(0);
                }
                now = money;
                long time = System.currentTimeMillis();
                if (time - lastSample >= 2000) {
                    lastSample = time;
                    HISTORY.add(money.getAsDouble() - start.getAsDouble());
                    if (HISTORY.size() > 70) HISTORY.remove(0);
                }
                return;
            }
        }
    }

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        if (!Settings.on("profit") || client.level == null || !onDonut(client)) return;
        if (now.isEmpty()) {
            g.text(client.font, "Profit: looking for your money...", 6, 6, 0xFFAAAAAA, true);
            return;
        }
        boolean effects = Settings.on("effects");
        long time = System.currentTimeMillis();
        double profit = now.getAsDouble() - start.getAsDouble();
        // the number rolls towards its new value
        shown = effects && Math.abs(profit - shown) > 1 ? shown + (profit - shown) * 0.12 : profit;
        double hours = Math.max(time - startTime, 60000) / 3600000.0;
        long seconds = (time - startTime) / 1000;
        int color = profit < 0 ? 0xFFFF5555 : 0xFF55FF55;

        int x = 6, y = 6, w = 150, h = 92;
        g.fillGradient(x, y, x + w, y + h, 0xE0101020, 0xC0000000);
        if (effects) Fx.border(g, x, y, w, h);
        g.text(client.font, "PROFIT TRACKER", x + 6, y + 5, effects ? Fx.rainbow(0) : 0xFFFFD700, true);
        Fx.centered(g, client.font, (shown > 0 ? "+" : "") + Money.write(shown), x + w / 2, y + 17, 2.0f, color);
        g.text(client.font, "Money " + Money.write(now.getAsDouble()), x + 6, y + 37, 0xFFFFFFFF, true);
        g.text(client.font, "Per hour " + Money.write(profit / hours), x + 6, y + 47, 0xFFBBBBBB, true);
        g.text(client.font, String.format(Locale.ROOT, "Time %d:%02d:%02d",
                seconds / 3600, seconds / 60 % 60, seconds % 60), x + 6, y + 57, 0xFFBBBBBB, true);

        double top = 1;
        for (double v : HISTORY) top = Math.max(top, Math.abs(v));
        int middle = y + 78;
        g.fill(x + 5, middle, x + w - 5, middle + 1, 0x40FFFFFF);
        for (int i = 0; i < HISTORY.size(); i++) {
            double v = HISTORY.get(i);
            int bar = (int) Math.round(v / top * 10);
            int left = x + 5 + i * 2;
            g.fill(left, middle - Math.max(bar, 0), left + 2, middle - Math.min(bar, 0) + 1,
                    v < 0 ? 0xFFFF5555 : 0xFF55FF55);
        }

        POPUPS.removeIf(p -> time - p.born() > 2200);
        if (!effects) return;
        for (Popup p : POPUPS) {
            float age = (time - p.born()) / 2200f;
            int alpha = Math.max(20, (int) (255 * (1 - age)));
            int rgb = p.change() < 0 ? 0xFF5555 : 0x55FF55;
            Fx.centered(g, client.font, (p.change() > 0 ? "+" : "") + Money.write(p.change()),
                    x + w + 34, y + 40 - (int) (age * 34), 1.5f, alpha << 24 | rgb);
        }
    }
}
