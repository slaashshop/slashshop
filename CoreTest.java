import dev.slashshop.core.*;

/** Run: javac -d /tmp/out src/main/java/dev/slashshop/core/*.java tools/CoreTest.java && java -cp /tmp/out CoreTest */
public class CoreTest {
    static int fails = 0;
    static void eq(Object a, Object b, String what) {
        if (!a.equals(b)) { fails++; System.out.println("FAIL " + what + ": got " + a + " expected " + b); }
        else System.out.println("ok   " + what);
    }
    public static void main(String[] x) {
        eq(Money.parse("$1,250").getAsLong(), 1250L, "parse $1,250");
        eq(Money.parse("2.5k").getAsLong(), 2500L, "parse 2.5k");
        eq(Money.parse("1M").getAsLong(), 1_000_000L, "parse 1M");
        eq(Money.parse("3.2b.").getAsLong(), 3_200_000_000L, "parse 3.2b.");
        eq(Money.parse("abc").isPresent(), false, "parse junk");
        eq(Money.parse("").isPresent(), false, "parse empty");
        eq(Money.format(1500), "$1.5K", "format 1500");
        eq(Money.format(-2_000_000), "-$2M", "format -2M");
        eq(Money.format(999), "$999", "format 999");
        eq(Money.format(1_234_567), "$1.23M", "format 1.23M");

        ProfitTracker p = new ProfitTracker();
        p.win(1000); p.win(500); p.loss(200);
        eq(p.net, 1300L, "net");
        eq(p.streak, -1, "streak after loss");
        p.loss(100); p.loss(100);
        eq(p.streak, -3, "loss streak");
        eq(p.games(), 5, "games");
        eq(Math.round(p.winRate()), 40L, "win rate");
        p.reset();
        eq(p.net, 0L, "reset");

        eq(TimerBook.parseDuration("1h30m").getAsLong(), 5_400_000L, "dur 1h30m");
        eq(TimerBook.parseDuration("45s").getAsLong(), 45_000L, "dur 45s");
        eq(TimerBook.parseDuration("90").getAsLong(), 5_400_000L, "dur bare minutes");
        eq(TimerBook.parseDuration("2d").getAsLong(), 172_800_000L, "dur 2d");
        eq(TimerBook.parseDuration("1x").isPresent(), false, "dur junk");
        eq(TimerBook.format(65_000), "1:05", "fmt 1:05");
        eq(TimerBook.format(3_725_000), "1:02:05", "fmt h:mm:ss");
        eq(TimerBook.format(0), "READY", "fmt ready");

        TimerBook t = new TimerBook();
        t.add("a", 1000, 0); t.add("b", 5000, 0);
        eq(t.collectExpired(500).size(), 0, "none expired");
        eq(t.collectExpired(1500).size(), 1, "one expired");
        eq(t.collectExpired(1600).size(), 0, "expired only once");
        eq(t.snapshot(2000).size(), 2, "linger");
        eq(t.snapshot(40_000).size(), 0, "pruned");

        System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
