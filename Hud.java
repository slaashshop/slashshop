package dev.slashshop.hud;

import dev.slashshop.Modules;
import dev.slashshop.config.Module;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Stacks enabled panels into the four screen corners. */
public final class Hud {
    private Hud() {}
    private static final int GAP = 4, MARGIN = 6;

    public static void register() { HudRenderCallback.EVENT.register((g, tick) -> render(g)); }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Font f = mc.font;
        long now = System.currentTimeMillis();
        int ox = Modules.OFF_X.getInt(), oy = Modules.OFF_Y.getInt();
        int W = g.guiWidth(), H = g.guiHeight();
        int tl = MARGIN + oy, tr = MARGIN + oy, bl = H - MARGIN - oy, br = H - MARGIN - oy;

        for (Module m : Modules.ALL) {
            if (!m.enabled || m.panel == null) continue;
            Panel p = m.panel;
            p.prepare(f, now);
            int w = p.width(), h = p.height();
            if (h <= 0) continue;
            switch (p.anchor) {
                case TOP_LEFT -> { p.render(g, f, MARGIN + ox, tl); tl += h + GAP; }
                case TOP_RIGHT -> { p.render(g, f, W - MARGIN - ox - w, tr); tr += h + GAP; }
                case BOTTOM_LEFT -> { bl -= h; p.render(g, f, MARGIN + ox, bl); bl -= GAP; }
                case BOTTOM_RIGHT -> { br -= h; p.render(g, f, W - MARGIN - ox - w, br); br -= GAP; }
            }
        }
    }
}
