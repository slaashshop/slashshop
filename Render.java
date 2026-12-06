package dev.slashshop.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Small 2D helpers: rounded rects, colors, logo. Colors are ARGB. */
public final class Render {
    private Render() {}

    public static int alpha(int rgb, int a) { return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF); }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255, aa = a >>> 24;
        int br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255, ba = b >>> 24;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
             | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    public static void rrect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < h; i++) {
            int dx = 0;
            if (i < r) dx = inset(r, i);
            else if (i >= h - r) dx = inset(r, h - 1 - i);
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, color);
        }
    }

    private static int inset(int r, int i) {
        double d = r - i - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
    }

    public static void outlined(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
        rrect(g, x, y, w, h, r, border);
        rrect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    public static void text(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, s, x, y, color, false);
    }

    public static void textRight(GuiGraphics g, Font f, String s, int right, int y, int color) {
        g.drawString(f, s, right - f.width(s), y, color, false);
    }

    /** SlashShop mark (orange tile with a white slash) plus wordmark. */
    public static void logo(GuiGraphics g, Font f, int x, int y, int accent) {
        rrect(g, x, y, 22, 22, 6, accent);
        for (int i = 0; i < 14; i++) {
            int off = (int) ((13 - i) * 0.5);
            g.fill(x + 7 + off, y + 4 + i, x + 10 + off, y + 5 + i, 0xFFFFFFFF);
        }
        text(g, f, "Slash", x + 29, y + 7, Theme.TEXT);
        text(g, f, "Shop", x + 29 + f.width("Slash"), y + 7, accent);
    }
}
