package dev.slashshop.hud;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** A HUD element. The HUD stacks panels per anchor corner. */
public abstract class Panel {
    public enum Anchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    public final Anchor anchor;
    protected Panel(Anchor anchor) { this.anchor = anchor; }

    /** Called once per frame before width()/height()/render(). */
    public void prepare(Font font, long now) { }
    public abstract int width();
    /** Return 0 to hide the panel this frame. */
    public abstract int height();
    public abstract void render(GuiGraphics g, Font font, int x, int y);
}
