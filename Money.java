package dev.slashshop.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.OptionalLong;

/** Parses and formats money strings like "$1,250", "2.5k", "1m". */
public final class Money {
    private Money() {}

    public static OptionalLong parse(String raw) {
        if (raw == null) return OptionalLong.empty();
        String s = raw.trim().toLowerCase().replace("$", "").replace(",", "").replace(" ", "");
        while (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        if (s.isEmpty()) return OptionalLong.empty();
        long mult = 1;
        switch (s.charAt(s.length() - 1)) {
            case 'k' -> mult = 1_000L;
            case 'm' -> mult = 1_000_000L;
            case 'b' -> mult = 1_000_000_000L;
            case 't' -> mult = 1_000_000_000_000L;
            default -> { }
        }
        if (mult != 1) s = s.substring(0, s.length() - 1);
        try {
            BigDecimal v = new BigDecimal(s).multiply(BigDecimal.valueOf(mult));
            return OptionalLong.of(v.setScale(0, RoundingMode.HALF_UP).longValueExact());
        } catch (NumberFormatException | ArithmeticException e) {
            return OptionalLong.empty();
        }
    }

    public static String format(long v) {
        String sign = v < 0 ? "-" : "";
        double a = Math.abs((double) v);
        String[] suffix = {"", "K", "M", "B", "T"};
        int i = 0;
        while (a >= 1000 && i < suffix.length - 1) { a /= 1000; i++; }
        String num = (i == 0) ? String.valueOf((long) a) : trim(String.format(java.util.Locale.ROOT, "%.2f", a));
        return sign + "$" + num + suffix[i];
    }

    private static String trim(String s) {
        if (s.indexOf('.') < 0) return s;
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
