package dev.slashshop.hud;

import dev.slashshop.gui.Render;
import dev.slashshop.gui.Theme;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Title plus label/value rows on a rounded dark card with an accent bar. */
public final class RowsPanel extends Panel {
    public record Row(String label, String value, int color) {
        public Row(String label, String value) { this(label, value, Theme.TEXT); }
    }

    private final String title;
    private final Supplier<List<Row>> rows;
    private List<Row> current = List.of();
    private int w;

    public RowsPanel(String title, Anchor anchor, Supplier<List<Row>> rows) {
        super(anchor); this.title = title; this.rows = rows;
    }

    @Override public void prepare(Font f, long now) {
        current = rows.get();
        int max = f.width(title);
        for (Row r : current) max = Math.max(max, f.width(r.label()) + 12 + f.width(r.value()));
        w = max + 16;
    }

    @Override public int width() { return w; }
    @Override public int height() { return current.isEmpty() ? 0 : 18 + current.size() * 10; }

    @Override public void render(GuiGraphics g, Font f, int x, int y) {
        int accent = Theme.accent();
        Render.rrect(g, x, y, w, height(), 5, 0xE0141516);
        Render.rrect(g, x, y + 3, 2, height() - 6, 1, accent);
        Render.text(g, f, title, x + 8, y + 5, accent);
        int ry = y + 17;
        for (Row r : current) {
            Render.text(g, f, r.label(), x + 8, ry, Theme.MUTED);
            Render.textRight(g, f, r.value(), x + w - 8, ry, r.color());
            ry += 10;
        }
    }
}
