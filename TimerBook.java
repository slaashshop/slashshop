package dev.slashshop.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Countdown timers (auction listings, cooldowns). */
public final class TimerBook {
    public static final long LINGER_MS = 30_000;

    public static final class Entry {
        public final String name;
        public final long endMs;
        boolean notified;
        Entry(String name, long endMs) { this.name = name; this.endMs = endMs; }
        public long remaining(long now) { return endMs - now; }
    }

    private final List<Entry> entries = new ArrayList<>();

    public synchronized void add(String name, long durationMs, long now) {
        entries.add(new Entry(name, now + durationMs));
    }

    /** Active and recently-expired timers, soonest first. */
    public synchronized List<Entry> snapshot(long now) {
        entries.removeIf(e -> now - e.endMs > LINGER_MS);
        List<Entry> out = new ArrayList<>(entries);
        out.sort(Comparator.comparingLong(e -> e.endMs));
        return out;
    }

    /** Timers that expired since the last call (each is returned once). */
    public synchronized List<Entry> collectExpired(long now) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (!e.notified && e.endMs <= now) { e.notified = true; out.add(e); }
        }
        return out;
    }

    public synchronized void clear() { entries.clear(); }

    private static final Pattern FULL = Pattern.compile("^(?:\\d+[dhms])+$");
    private static final Pattern PART = Pattern.compile("(\\d+)([dhms])");

    /** "1h30m", "45s", "2d", or a bare number meaning minutes. */
    public static OptionalLong parseDuration(String raw) {
        if (raw == null) return OptionalLong.empty();
        String s = raw.trim().toLowerCase();
        try {
            if (s.matches("\\d+")) return OptionalLong.of(Long.parseLong(s) * 60_000L);
            if (!FULL.matcher(s).matches()) return OptionalLong.empty();
            long total = 0;
            Matcher m = PART.matcher(s);
            while (m.find()) {
                long n = Long.parseLong(m.group(1));
                total += n * switch (m.group(2).charAt(0)) {
                    case 'd' -> 86_400_000L;
                    case 'h' -> 3_600_000L;
                    case 'm' -> 60_000L;
                    default -> 1_000L;
                };
            }
            return total > 0 ? OptionalLong.of(total) : OptionalLong.empty();
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }

    public static String format(long ms) {
        if (ms <= 0) return "READY";
        long s = (ms + 999) / 1000;
        long d = s / 86400, h = (s % 86400) / 3600, m = (s % 3600) / 60, sec = s % 60;
        if (d > 0) return d + "d " + h + "h";
        if (h > 0) return String.format("%d:%02d:%02d", h, m, sec);
        return String.format("%d:%02d", m, sec);
    }
}
