package dev.slashshop.config;

/** A configurable value attached to a module. */
public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }
    public abstract Object save();
    public abstract void load(Object raw);

    public static final class Bool extends Setting {
        private boolean value;
        public Bool(String name, boolean def) { super(name); value = def; }
        public boolean get() { return value; }
        public void set(boolean v) { value = v; }
        public void toggle() { value = !value; }
        @Override public Object save() { return value; }
        @Override public void load(Object raw) { if (raw instanceof Boolean b) value = b; }
    }

    public static final class Num extends Setting {
        public final double min, max, step;
        private double value;
        public Num(String name, double def, double min, double max, double step) {
            super(name); this.value = def; this.min = min; this.max = max; this.step = step;
        }
        public double get() { return value; }
        public int getInt() { return (int) Math.round(value); }
        public double ratio() { return (value - min) / (max - min); }
        public void setFromRatio(double r) {
            r = Math.max(0, Math.min(1, r));
            double v = min + r * (max - min);
            if (step > 0) v = Math.round(v / step) * step;
            value = Math.max(min, Math.min(max, v));
        }
        public String display() {
            return step >= 1 ? String.valueOf(getInt()) : String.format(java.util.Locale.ROOT, "%.1f", value);
        }
        @Override public Object save() { return value; }
        @Override public void load(Object raw) { if (raw instanceof Number n) value = Math.max(min, Math.min(max, n.doubleValue())); }
    }

    public static final class Choice extends Setting {
        public final String[] options;
        private int index;
        public Choice(String name, int def, String... options) { super(name); this.options = options; this.index = def; }
        public int index() { return index; }
        public String get() { return options[index]; }
        public void cycle(int dir) { index = Math.floorMod(index + dir, options.length); }
        @Override public Object save() { return index; }
        @Override public void load(Object raw) {
            if (raw instanceof Number n && n.intValue() >= 0 && n.intValue() < options.length) index = n.intValue();
        }
    }
}
