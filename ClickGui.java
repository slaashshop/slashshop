package dev.slashshop.gui;

import dev.slashshop.Modules;
import dev.slashshop.SlashShop;
import dev.slashshop.config.Category;
import dev.slashshop.config.Config;
import dev.slashshop.config.Module;
import dev.slashshop.config.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** SlashShop ClickGUI. Left click a card to toggle it, right click to open its settings. */
public class ClickGui extends Screen {
    private static final int W = 540, H = 344, SIDE = 128, CARD_H = 30, ROW_H = 20;
    private static Category tab = Category.GAMBLING;

    private interface Click { void on(double mx, int button); }
    private record Region(int x, int y, int w, int h, boolean clipped, Click click) {
        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Region> regions = new ArrayList<>();
    private float open, scroll, scrollTarget;
    private int contentTop, contentBottom;
    private Setting.Num dragNum;
    private int dragX, dragW;

    public ClickGui() { super(Component.literal("SlashShop")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) { /* custom dim in render() */ }
    @Override public void onClose() { Config.save(); super.onClose(); }

    // ---------------------------------------------------------------- render
    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        open += (1f - open) * 0.22f;
        regions.clear();
        int accent = Theme.accent();

        g.fill(0, 0, width, height, Render.alpha(0x000000, (int) (140 * open)));
        int x0 = (width - W) / 2, y0 = (height - H) / 2 + (int) ((1 - open) * 14);
        Render.outlined(g, x0, y0, W, H, 9, Theme.CHARCOAL, Theme.BORDER);

        // Sidebar
        Render.rrect(g, x0 + 6, y0 + 6, SIDE - 6, H - 12, 7, Theme.BLACK);
        Render.logo(g, font, x0 + 16, y0 + 16, accent);
        int ty = y0 + 58;
        for (Category c : Category.values()) {
            final Category cc = c;
            boolean sel = c == tab;
            boolean hov = mx >= x0 + 12 && mx < x0 + SIDE - 12 && my >= ty && my < ty + 26;
            if (sel) Render.rrect(g, x0 + 12, ty, SIDE - 24, 26, 6, Render.alpha(accent, 48));
            else if (hov) Render.rrect(g, x0 + 12, ty, SIDE - 24, 26, 6, 0x22FFFFFF);
            Render.rrect(g, x0 + 20, ty + 5, 16, 16, 5, sel ? accent : 0xFF2A2C2F);
            Render.text(g, font, c.icon, x0 + 28 - font.width(c.icon) / 2, ty + 9, sel ? Theme.CHARCOAL : Theme.MUTED);
            Render.text(g, font, c.label, x0 + 44, ty + 9, sel ? Theme.TEXT : Theme.MUTED);
            regions.add(new Region(x0 + 12, ty, SIDE - 24, 26, false, (m, b) -> { tab = cc; scroll = scrollTarget = 0; }));
            ty += 30;
        }
        Render.text(g, font, "v" + SlashShop.VERSION, x0 + 18, y0 + H - 20, Theme.MUTED);

        // Content header
        int cx = x0 + SIDE + 10, cw = W - SIDE - 18;
        contentTop = y0 + 42;
        contentBottom = y0 + H - 26;
        Render.text(g, font, tab.label, cx, y0 + 14, Theme.TEXT);
        Render.text(g, font, tab.blurb, cx, y0 + 26, Theme.MUTED);
        g.fill(cx, y0 + 38, cx + cw, y0 + 39, Theme.BORDER);

        if (tab == Category.ABOUT) renderAbout(g, cx, contentTop + 6, cw, accent);
        else renderModules(g, cx, cw, mx, my, accent);

        if (tab != Category.ABOUT)
            Render.text(g, font, "Left click: toggle   Right click: settings", cx, y0 + H - 18, Theme.MUTED);

        if (dragNum != null) dragNum.setFromRatio((mx - dragX) / (double) dragW);
    }

    private int cardHeight(Module m) {
        if (m.settings.isEmpty()) return CARD_H;
        return CARD_H + (int) ((m.settings.size() * ROW_H + 8) * m.expandAnim);
    }

    private void renderModules(GuiGraphics g, int cx, int cw, int mx, int my, int accent) {
        List<Module> mods = Modules.of(tab);
        int total = 0;
        for (Module m : mods) total += cardHeight(m) + 6;
        float maxScroll = Math.max(0, total - (contentBottom - contentTop));
        scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget));
        scroll += (scrollTarget - scroll) * 0.3f;

        g.enableScissor(cx - 2, contentTop, cx + cw + 2, contentBottom);
        int y = contentTop + 6 - (int) scroll;
        for (Module m : mods) {
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;
            m.expandAnim += ((m.expanded ? 1f : 0f) - m.expandAnim) * 0.25f;
            int ch = cardHeight(m);
            if (y + ch > contentTop && y < contentBottom) drawCard(g, m, cx, y, cw, ch, mx, my, accent);
            y += ch + 6;
        }
        g.disableScissor();
    }

    private void drawCard(GuiGraphics g, Module m, int cx, int y, int cw, int ch, int mx, int my, int accent) {
        boolean hov = mx >= cx && mx < cx + cw && my >= y && my < y + CARD_H && my >= contentTop && my < contentBottom;
        Render.outlined(g, cx, y, cw, ch, 7, hov ? 0xFF202225 : 0xFF18191B,
            Render.lerp(0xFF2E3033, accent, m.anim * 0.6f));
        Render.text(g, font, m.name, cx + 12, y + 7, Theme.TEXT);
        String desc = m.desc;
        while (font.width(desc) > cw - 100 && desc.length() > 4) desc = desc.substring(0, desc.length() - 2);
        if (!desc.equals(m.desc)) desc += "...";
        Render.text(g, font, desc, cx + 12, y + 18, Theme.MUTED);

        int sx = cx + cw - 42, sy = y + 8;
        Render.rrect(g, sx, sy, 30, 14, 7, Render.lerp(0xFF3A3C40, accent, m.anim));
        Render.rrect(g, sx + 2 + (int) (16 * m.anim), sy + 2, 10, 10, 5, 0xFFFFFFFF);
        if (!m.settings.isEmpty()) Render.text(g, font, m.expanded ? "v" : ">", sx - 12, y + 11, Theme.MUTED);

        regions.add(new Region(cx, y, cw, CARD_H, true, (mxx, b) -> {
            if (b == 0) m.enabled = !m.enabled;
            else if (b == 1 && !m.settings.isEmpty()) m.expanded = !m.expanded;
        }));

        if (m.expandAnim > 0.02f && !m.settings.isEmpty()) {
            g.enableScissor(cx, y + CARD_H, cx + cw, y + ch);
            int sy2 = y + CARD_H + 4;
            for (Setting s : m.settings) {
                drawSetting(g, s, cx, sy2, cw, mx, my, accent, m.expandAnim > 0.9f);
                sy2 += ROW_H;
            }
            g.disableScissor();
        }
    }

    private void drawSetting(GuiGraphics g, Setting s, int cx, int y, int cw, int mx, int my, int accent, boolean interactive) {
        Render.text(g, font, s.name, cx + 14, y + 6, Theme.TEXT);
        int right = cx + cw - 14;
        if (s instanceof Setting.Bool b) {
            Render.rrect(g, right - 24, y + 4, 24, 12, 6, b.get() ? accent : 0xFF3A3C40);
            Render.rrect(g, right - 22 + (b.get() ? 12 : 0), y + 6, 8, 8, 4, 0xFFFFFFFF);
            if (interactive) regions.add(new Region(cx + 8, y, cw - 16, ROW_H, true, (m, btn) -> b.toggle()));
        } else if (s instanceof Setting.Num n) {
            int tw = 110, tx = right - tw;
            Render.textRight(g, font, n.display(), tx - 8, y + 6, Theme.MUTED);
            Render.rrect(g, tx, y + 8, tw, 4, 2, 0xFF3A3C40);
            int fillW = (int) (tw * n.ratio());
            Render.rrect(g, tx, y + 8, Math.max(4, fillW), 4, 2, accent);
            Render.rrect(g, tx + Math.max(0, fillW - 4), y + 5, 8, 10, 4, 0xFFFFFFFF);
            if (interactive) regions.add(new Region(tx - 4, y, tw + 8, ROW_H, true, (m, btn) -> {
                dragNum = n; dragX = tx; dragW = tw; n.setFromRatio((m - tx) / (double) tw);
            }));
        } else if (s instanceof Setting.Choice c) {
            String label = "<  " + c.get() + "  >";
            Render.textRight(g, font, label, right, y + 6, accent);
            if (interactive) regions.add(new Region(right - font.width(label) - 8, y, font.width(label) + 16, ROW_H, true,
                (m, btn) -> c.cycle(btn == 1 ? -1 : 1)));
        }
    }

    private void renderAbout(GuiGraphics g, int cx, int y, int cw, int accent) {
        Render.outlined(g, cx, y, cw, 188, 7, 0xFF18191B, 0xFF2E3033);
        Render.logo(g, font, cx + 14, y + 14, accent);
        Render.text(g, font, "Version " + SlashShop.VERSION, cx + 14, y + 46, Theme.MUTED);
        String[] lines = {
            "A DonutSMP gambling, economy and auction utility client",
            "with CPvP and PvP essentials. No hacks, only information.",
            "",
            "Open GUI:   Right Shift (rebind in Controls)",
            "Commands:   /ss won <amt>   /ss lost <amt>   /ss reset",
            "            /ss timer <30m|1h30m> <name>   /ss debug",
            "Config:     config/slashshop.json (chat patterns too)",
            "",
            "Not affiliated with DonutSMP, Mojang or Microsoft."
        };
        int ly = y + 66;
        for (String l : lines) { Render.text(g, font, l, cx + 14, ly, l.startsWith("Not") ? Theme.MUTED : Theme.TEXT); ly += 12; }
    }

    // ---------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int btn = event.button();
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (r.clipped() && (my < contentTop || my > contentBottom)) continue;
            if (r.hit(mx, my)) { r.click().on(mx, btn); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragNum = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scrollTarget -= (float) (sy * 24);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(event);
    }
}
