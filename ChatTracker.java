package dev.slashshop;

import dev.slashshop.config.Config;
import dev.slashshop.core.Money;
import java.util.regex.Matcher;
import net.minecraft.ChatFormatting;

/** Reads chat lines and feeds the gamble and balance trackers. Patterns are in config/slashshop.json. */
public final class ChatTracker {
    private ChatTracker() {}
    private static boolean limitWarned;

    public static void handle(String raw) {
        String s = ChatFormatting.stripFormatting(raw);
        if (s == null || s.isBlank()) return;
        if (Config.data.debugChat) SlashShop.LOG.info("[chat] {}", s);

        if (Modules.GAMBLE.enabled && Modules.G_AUTO.get()) {
            Matcher w = Config.win.matcher(s);
            if (w.find()) { Money.parse(w.group(1)).ifPresent(ChatTracker::won); return; }
            Matcher l = Config.loss.matcher(s);
            if (l.find()) { Money.parse(l.group(1)).ifPresent(ChatTracker::lost); return; }
        }
        if (Modules.BALANCE.enabled && Modules.B_AUTO.get()) {
            Matcher b = Config.balance.matcher(s);
            if (b.find()) Money.parse(b.group(1)).ifPresent(ChatTracker::setBalance);
        }
    }

    public static void won(long amt) { SlashShop.tracker.win(amt); checkAlerts(); }
    public static void lost(long amt) { SlashShop.tracker.loss(amt); checkAlerts(); }

    public static void setBalance(long v) {
        SlashShop.balance = v;
        if (SlashShop.startBalance < 0) SlashShop.startBalance = v;
    }

    public static void resetAlerts() { limitWarned = false; }

    private static void checkAlerts() {
        var t = SlashShop.tracker;
        long limit = (long) Modules.G_LIMIT.get() * 1000L;
        boolean over = limit > 0 && t.net <= -limit;
        if (over && !limitWarned) {
            Notifier.say("§cLoss limit reached: " + Money.format(t.net) + ". Consider stopping for now.");
            if (Modules.G_SOUND.get()) Notifier.ping();
        }
        limitWarned = over;

        int n = Modules.G_STREAK.getInt();
        if (n > 0 && t.streak <= -n && (-t.streak) % n == 0) {
            Notifier.say("§e" + (-t.streak) + " losses in a row. Maybe take a break?");
            if (Modules.G_SOUND.get()) Notifier.ping();
        }
    }
}
