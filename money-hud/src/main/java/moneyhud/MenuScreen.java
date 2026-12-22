package moneyhud;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static int tab = 0;

    public MenuScreen() {
        super(Component.literal("Money HUD"));
    }

    @Override
    protected void init() {
        String[] tabs = {"Profit", "Payments", "Streak"};
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            Button button = Button.builder(Component.literal(tabs[i]), b -> {
                tab = index;
                rebuildWidgets();
            }).bounds(width / 2 - 107 + i * 72, 6, 70, 20).build();
            button.active = tab != i;
            addRenderableWidget(button);
        }
        if (tab == 2) {
            row(Component.literal("+1 Win"), 50, Streak::win);
            row(Component.literal("+1 Loss"), 74, Streak::loss);
            row(Component.literal("Undo last click"), 98, Streak::undo);
            toggle("Streak counter", "streakPanel", 122);
            row(Component.literal("Reset streaks"), 146, () -> {
                Settings.set("streak", 0);
                Settings.set("best", 0);
                Settings.set("worst", 0);
            });
            return;
        }
        if (tab == 0) {
            toggle("Profit panel", "profit", 50);
            toggle("Effects", "effects", 74);
            row(Component.literal("Reset profit"), 98, ProfitTracker::reset);
            return;
        }
        if (tab == 1) {
            toggle("Payment alerts", "alerts", 50);
            toggle("Effects", "effects", 74);
            toggle("Sound effects", "sound", 98);
            String[] names = {"any amount", "$10K+", "$100K+", "$1M+"};
            int now = Settings.number("minimum") % names.length;
            row(Component.literal("Alert for: " + names[now]), 122, () -> {
                Settings.set("minimum", (now + 1) % names.length);
                rebuildWidgets();
            });
            for (int i = 0; i < PaymentAlert.TIER_NAMES.length; i++) {
                int tier = i;
                row(Component.literal("Test: " + PaymentAlert.TIER_NAMES[i] + " ("
                        + Money.write(PaymentAlert.TEST_AMOUNTS[i]) + ")"), 146 + i * 22, () -> {
                    PaymentAlert.test(tier);
                    onClose();
                });
            }
            return;
        }
    }

    private void toggle(String label, String key, int y) {
        row(Component.literal(label + ": " + (Settings.on(key) ? "ON" : "OFF")), y, () -> {
            Settings.set(key, !Settings.on(key));
            rebuildWidgets();
        });
    }

    private void row(Component label, int y, Runnable action) {
        addRenderableWidget(Button.builder(label, b -> action.run()).bounds(width / 2 - 80, y, 160, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
