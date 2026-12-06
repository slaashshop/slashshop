package dev.slashshop.hud;

import dev.slashshop.Modules;
import dev.slashshop.gui.Render;
import dev.slashshop.gui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Armor durability, CPvP item counters and keystrokes. */
public final class ItemPanels {
    private ItemPanels() {}

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static final class Armor extends Panel {
        private final List<ItemStack> stacks = new ArrayList<>();
        public Armor() { super(Anchor.BOTTOM_RIGHT); }
        @Override public void prepare(Font f, long now) {
            stacks.clear();
            var p = Minecraft.getInstance().player;
            if (p == null) return;
            for (EquipmentSlot s : ARMOR) { ItemStack st = p.getItemBySlot(s); if (!st.isEmpty()) stacks.add(st); }
        }
        @Override public int width() { return 58; }
        @Override public int height() { return stacks.isEmpty() ? 0 : stacks.size() * 18 + 6; }
        @Override public void render(GuiGraphics g, Font f, int x, int y) {
            Render.rrect(g, x, y, width(), height(), 5, 0xE0141516);
            int ry = y + 3;
            for (ItemStack st : stacks) {
                g.renderItem(st, x + 4, ry);
                if (st.getMaxDamage() > 0) {
                    float pct = 100f * (st.getMaxDamage() - st.getDamageValue()) / st.getMaxDamage();
                    int c = Render.lerp(Theme.BAD, Theme.GOOD, pct / 100f);
                    Render.text(g, f, Math.round(pct) + "%", x + 24, ry + 4, c);
                }
                ry += 18;
            }
        }
    }

    public static final class Counters extends Panel {
        private record Entry(Item item, int count) {}
        private final List<Entry> entries = new ArrayList<>();
        public Counters() { super(Anchor.BOTTOM_RIGHT); }

        private static int count(Item item) {
            var p = Minecraft.getInstance().player;
            if (p == null) return 0;
            var inv = p.getInventory();
            int n = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                if (st.is(item)) n += st.getCount();
            }
            return n;
        }

        @Override public void prepare(Font f, long now) {
            entries.clear();
            if (Modules.C_TOTEM.get()) entries.add(new Entry(Items.TOTEM_OF_UNDYING, count(Items.TOTEM_OF_UNDYING)));
            if (Modules.C_CRYSTAL.get()) entries.add(new Entry(Items.END_CRYSTAL, count(Items.END_CRYSTAL)));
            if (Modules.C_OBBY.get()) entries.add(new Entry(Items.OBSIDIAN, count(Items.OBSIDIAN)));
            if (Modules.C_GAP.get()) entries.add(new Entry(Items.GOLDEN_APPLE, count(Items.GOLDEN_APPLE)));
            if (Modules.C_PEARL.get()) entries.add(new Entry(Items.ENDER_PEARL, count(Items.ENDER_PEARL)));
            if (Modules.C_XP.get()) entries.add(new Entry(Items.EXPERIENCE_BOTTLE, count(Items.EXPERIENCE_BOTTLE)));
        }
        @Override public int width() { return 50; }
        @Override public int height() { return entries.isEmpty() ? 0 : entries.size() * 18 + 6; }
        @Override public void render(GuiGraphics g, Font f, int x, int y) {
            Render.rrect(g, x, y, width(), height(), 5, 0xE0141516);
            int ry = y + 3;
            for (Entry e : entries) {
                g.renderItem(new ItemStack(e.item()), x + 4, ry);
                Render.text(g, f, String.valueOf(e.count()), x + 24, ry + 4, e.count() == 0 ? Theme.BAD : Theme.TEXT);
                ry += 18;
            }
        }
    }

    public static final class Keystrokes extends Panel {
        public Keystrokes() { super(Anchor.BOTTOM_LEFT); }
        @Override public int width() { return 70; }
        @Override public int height() { return 22 * 2 + 4 + 14 + 2 + (Modules.K_MOUSE.get() ? 24 : 0); }

        private void key(GuiGraphics g, Font f, int x, int y, int w, int h, String label, boolean down, String sub) {
            int accent = Theme.accent();
            Render.rrect(g, x, y, w, h, 4, down ? Render.alpha(accent, 220) : 0xB0141516);
            int ty = sub == null ? y + (h - 8) / 2 : y + 4;
            Render.text(g, f, label, x + (w - f.width(label)) / 2, ty, down ? 0xFF1E1F22 : Theme.TEXT);
            if (sub != null) Render.text(g, f, sub, x + (w - f.width(sub)) / 2, y + 13, down ? 0xFF1E1F22 : Theme.MUTED);
        }

        @Override public void render(GuiGraphics g, Font f, int x, int y) {
            var o = Minecraft.getInstance().options;
            key(g, f, x + 24, y, 22, 20, "W", o.keyUp.isDown(), null);
            key(g, f, x, y + 22, 22, 20, "A", o.keyLeft.isDown(), null);
            key(g, f, x + 24, y + 22, 22, 20, "S", o.keyDown.isDown(), null);
            key(g, f, x + 48, y + 22, 22, 20, "D", o.keyRight.isDown(), null);
            key(g, f, x, y + 44, 70, 14, "SPACE", o.keyJump.isDown(), null);
            if (Modules.K_MOUSE.get()) {
                boolean cps = Modules.K_CPS.get();
                key(g, f, x, y + 60, 34, 22, "LMB", Cps.leftDown, cps ? Cps.left() + " CPS" : null);
                key(g, f, x + 36, y + 60, 34, 22, "RMB", Cps.rightDown, cps ? Cps.right() + " CPS" : null);
            }
        }
    }
}
