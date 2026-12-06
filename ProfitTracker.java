package dev.slashshop.core;

/** Session gambling statistics. */
public final class ProfitTracker {
    public int wins, losses, streak; // streak > 0 = win streak, < 0 = loss streak
    public long net, biggestWin, biggestLoss;
    public long startMs = System.currentTimeMillis();

    public void win(long amount) {
        amount = Math.abs(amount);
        wins++; net += amount; biggestWin = Math.max(biggestWin, amount);
        streak = streak > 0 ? streak + 1 : 1;
    }

    public void loss(long amount) {
        amount = Math.abs(amount);
        losses++; net -= amount; biggestLoss = Math.max(biggestLoss, amount);
        streak = streak < 0 ? streak - 1 : -1;
    }

    public void reset() {
        wins = losses = streak = 0; net = biggestWin = biggestLoss = 0;
        startMs = System.currentTimeMillis();
    }

    public int games() { return wins + losses; }
    public double winRate() { return games() == 0 ? 0 : 100.0 * wins / games(); }
    public long sessionMs(long now) { return Math.max(0, now - startMs); }

    public long perHour(long now) {
        long ms = sessionMs(now);
        return ms < 60_000 ? 0 : (long) (net * 3_600_000.0 / ms);
    }
}
