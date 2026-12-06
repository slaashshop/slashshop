package dev.slashshop.gui;

import dev.slashshop.Modules;

public final class Theme {
    private Theme() {}
    public static final int CHARCOAL = 0xFF1E1F22;
    public static final int BLACK = 0xFF0F1011;
    public static final int BORDER = 0xFF35373B;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9A9DA3;
    public static final int GOOD = 0xFF5FD38D;
    public static final int BAD = 0xFFFF6B5E;

    public static final String[] NAMES = {"Orange", "Ember", "Amber", "Sky", "Mint", "Rose", "Violet", "Custom"};
    private static final int[] COLORS = {0xFFFF7A1A, 0xFFFF4D2E, 0xFFFFB020, 0xFF4DA3FF, 0xFF3DDC97, 0xFFFF5C8A, 0xFF9B6BFF};

    public static int accent() {
        int i = Modules.ACCENT.index();
        if (i < COLORS.length) return COLORS[i];
        return 0xFF000000 | (Modules.RED.getInt() << 16) | (Modules.GREEN.getInt() << 8) | Modules.BLUE.getInt();
    }
}
