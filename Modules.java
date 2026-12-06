package dev.slashshop;

import dev.slashshop.config.Category;
import dev.slashshop.config.Module;
import dev.slashshop.config.Setting;
import dev.slashshop.core.Money;
import dev.slashshop.core.TimerBook;
import dev.slashshop.gui.Render;
import dev.slashshop.gui.Theme;
import dev.slashshop.hud.ItemPanels;
import dev.slashshop.hud.Panel;
import dev.slashshop.hud.RowsPanel;
import dev.slashshop.hud.RowsPanel.Row;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

/** Every module and setting in one place. */
public final class Modules {
    private Modules() {}
    public static final List<Module> ALL = new ArrayList<>();

    private static Module reg(Module m) { ALL.add(m); return m; }
    public static List<Module> of(Category c) { return ALL.stream().filter(m -> m.category == c).toList(); }

    // ---------------- Client ----------------
    public static final Module THEME = reg(new Module("Theme", "Accent color for the GUI and HUD", Category.CLIENT, true));
    public static final Setting.Choice ACCENT = THEME.add(new Setting.Choice("Accent", 0, Theme.NAMES));
    public static final Setting.Num RED = THEME.add(new Setting.Num("Custom red", 255, 0, 255, 1));
    public static final Setting.Num GREEN = THEME.add(new Setting.Num("Custom green", 122, 0, 255, 1));
    public static final Setting.Num BLUE = THEME.add(new Setting.Num("Custom blue", 26, 0, 255, 1));

    public static final Module LAYOUT = reg(new Module("HUD Layout", "Shift every HUD corner stack", Category.CLIENT, true));
    public static final Setting.Num OFF_X = LAYOUT.add(new Setting.Num("Offset X", 0, 0, 200, 1));
    public static final Setting.Num OFF_Y = LAYOUT.add(new Setting.Num("Offset Y", 0, 0, 200, 1));

    public static final Module WATERMARK = reg(new Module("Watermark", "SlashShop logo on the HUD", Category.CLIENT, true)
        .panel(new Panel(Panel.Anchor.TOP_LEFT) {
            @Override public int width() { return 108; }
            @Override public int height() { return 28; }
            @Override public void render(GuiGraphics g, Font f, int x, int y) {
                Render.rrect(g, x, y, width(), height(), 6, 0xE0141516);
                Render.logo(g, f, x + 4, y + 3, Theme.accent());
                Render.text(g, f, "v" + SlashShop.VERSION, x + width() - f.width("v" + SlashShop.VERSION) - 4, y + 17, Theme.MUTED);
            }
        }));

    // ---------------- Gambling ----------------
    public static final Module GAMBLE = reg(new Module("Gamble Tracker", "Session profit, win rate, streaks", Category.GAMBLING, true));
    public static final Setting.Bool G_AUTO = GAMBLE.add(new Setting.Bool("Auto-detect chat", true));
    public static final Setting.Bool G_RATE = GAMBLE.add(new Setting.Bool("Show win rate", true));
    public static final Setting.Bool G_HOUR = GAMBLE.add(new Setting.Bool("Show per hour", true));
    public static final Setting.Bool G_STREAK_SHOW = GAMBLE.add(new Setting.Bool("Show streak", true));
    public static final Setting.Num G_LIMIT = GAMBLE.add(new Setting.Num("Loss limit (K)", 0, 0, 100000, 100));
    public static final Setting.Num G_STREAK = GAMBLE.add(new Setting.Num("Loss streak alert", 5, 0, 20, 1));
    public static final Setting.Bool G_SOUND = GAMBLE.add(new Setting.Bool("Alert sound", true));

    static {
        GAMBLE.panel(new RowsPanel("Gambling", Panel.Anchor.TOP_LEFT, () -> {
            var t = SlashShop.tracker;
            long now = System.currentTimeMillis();
            List<Row> r = new ArrayList<>();
            r.add(new Row("Profit", Money.format(t.net), t.net >= 0 ? Theme.GOOD : Theme.BAD));
            r.add(new Row("Record", t.wins + "W - " + t.losses + "L"));
            if (G_RATE.get()) r.add(new Row("Win rate", String.format("%.0f%%", t.winRate())));
            if (G_STREAK_SHOW.get() && t.streak != 0)
                r.add(new Row("Streak", Math.abs(t.streak) + (t.streak > 0 ? "W" : "L"), t.streak > 0 ? Theme.GOOD : Theme.BAD));
            if (G_HOUR.get()) r.add(new Row("Per hour", Money.format(t.perHour(now)), t.perHour(now) >= 0 ? Theme.GOOD : Theme.BAD));
            r.add(new Row("Session", TimerBook.format(t.sessionMs(now) + 999).replace("READY", "0:00")));
            return r;
        }));
    }

    // ---------------- Economy ----------------
    public static final Module AUCTION = reg(new Module("Auction Timers", "Countdowns for listings and cooldowns", Category.ECONOMY, true));
    public static final Setting.Num A_MAX = AUCTION.add(new Setting.Num("Max shown", 5, 1, 10, 1));
    public static final Setting.Bool A_CHAT = AUCTION.add(new Setting.Bool("Chat alert", true));
    public static final Setting.Bool A_SOUND = AUCTION.add(new Setting.Bool("Alert sound", true));

    static {
        AUCTION.panel(new RowsPanel("Auction Timers", Panel.Anchor.TOP_RIGHT, () -> {
            long now = System.currentTimeMillis();
            List<Row> r = new ArrayList<>();
            for (var e : SlashShop.timers.snapshot(now)) {
                if (r.size() >= A_MAX.getInt()) break;
                long rem = e.remaining(now);
                String name = e.name.length() > 16 ? e.name.substring(0, 15) + "…" : e.name;
                r.add(new Row(name, TimerBook.format(rem), rem <= 0 ? Theme.GOOD : rem < 60_000 ? 0xFFFFB020 : Theme.TEXT));
            }
            return r;
        }));
    }

    public static final Module BALANCE = reg(new Module("Balance Tracker", "Balance and change this session", Category.ECONOMY, true));
    public static final Setting.Bool B_AUTO = BALANCE.add(new Setting.Bool("Auto-detect chat", true));
    public static final Setting.Bool B_CHANGE = BALANCE.add(new Setting.Bool("Show change", true));

    static {
        BALANCE.panel(new RowsPanel("Balance", Panel.Anchor.TOP_LEFT, () -> {
            List<Row> r = new ArrayList<>();
            if (SlashShop.balance < 0) return r; // hidden until a balance has been seen (run /bal)
            r.add(new Row("Balance", Money.format(SlashShop.balance)));
            if (B_CHANGE.get() && SlashShop.startBalance >= 0) {
                long d = SlashShop.balance - SlashShop.startBalance;
                r.add(new Row("Change", (d >= 0 ? "+" : "") + Money.format(d), d >= 0 ? Theme.GOOD : Theme.BAD));
            }
            return r;
        }));
    }

    public static final Module QUICK = reg(new Module("Quick Commands", "Keybinds for /ah, /shop, /bal (set in Controls)", Category.ECONOMY, true));

    // ---------------- PvP ----------------
    public static final Module ARMOR = reg(new Module("Armor HUD", "Armor pieces with durability", Category.PVP, true).panel(new ItemPanels.Armor()));

    public static final Module COUNTERS = reg(new Module("Item Counters", "CPvP consumables in your inventory", Category.PVP, true).panel(new ItemPanels.Counters()));
    public static final Setting.Bool C_TOTEM = COUNTERS.add(new Setting.Bool("Totems", true));
    public static final Setting.Bool C_CRYSTAL = COUNTERS.add(new Setting.Bool("End crystals", true));
    public static final Setting.Bool C_OBBY = COUNTERS.add(new Setting.Bool("Obsidian", true));
    public static final Setting.Bool C_GAP = COUNTERS.add(new Setting.Bool("Golden apples", true));
    public static final Setting.Bool C_PEARL = COUNTERS.add(new Setting.Bool("Ender pearls", false));
    public static final Setting.Bool C_XP = COUNTERS.add(new Setting.Bool("XP bottles", false));

    public static final Module KEYS = reg(new Module("Keystrokes", "WASD, jump and mouse buttons with CPS", Category.PVP, true).panel(new ItemPanels.Keystrokes()));
    public static final Setting.Bool K_MOUSE = KEYS.add(new Setting.Bool("Show mouse", true));
    public static final Setting.Bool K_CPS = KEYS.add(new Setting.Bool("Show CPS", true));

    // ---------------- HUD ----------------
    public static final Module INFO = reg(new Module("Info HUD", "FPS, ping and coordinates", Category.HUD, true));
    public static final Setting.Bool I_FPS = INFO.add(new Setting.Bool("FPS", true));
    public static final Setting.Bool I_PING = INFO.add(new Setting.Bool("Ping", true));
    public static final Setting.Bool I_XYZ = INFO.add(new Setting.Bool("Coordinates", true));

    static {
        INFO.panel(new RowsPanel("Info", Panel.Anchor.TOP_LEFT, () -> {
            Minecraft mc = Minecraft.getInstance();
            List<Row> r = new ArrayList<>();
            if (mc.player == null) return r;
            if (I_FPS.get()) r.add(new Row("FPS", String.valueOf(mc.getFps())));
            if (I_PING.get() && mc.getConnection() != null) {
                var pi = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (pi != null) r.add(new Row("Ping", pi.getLatency() + " ms"));
            }
            if (I_XYZ.get()) {
                var p = mc.player.blockPosition();
                r.add(new Row("XYZ", p.getX() + " " + p.getY() + " " + p.getZ()));
            }
            return r;
        }));
    }

    public static final Module POTIONS = reg(new Module("Potion HUD", "Active effects and time left", Category.HUD, true));

    static {
        POTIONS.panel(new RowsPanel("Effects", Panel.Anchor.TOP_RIGHT, () -> {
            Minecraft mc = Minecraft.getInstance();
            List<Row> r = new ArrayList<>();
            if (mc.player == null) return r;
            for (MobEffectInstance e : mc.player.getActiveEffects()) {
                String name = e.getEffect().value().getDisplayName().getString();
                if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
                String time = e.isInfiniteDuration() ? "inf" : TimerBook.format(e.getDuration() * 50L);
                int c = !e.isInfiniteDuration() && e.getDuration() < 200 ? Theme.BAD : Theme.TEXT;
                r.add(new Row(name, time, c));
            }
            return r;
        }));
    }
}
