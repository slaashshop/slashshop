package dev.slashshop;

import dev.slashshop.core.ProfitTracker;
import dev.slashshop.core.TimerBook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared runtime state. */
public final class SlashShop {
    private SlashShop() {}
    public static final String NAME = "SlashShop";
    public static final String VERSION = "1.0.0";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    public static final ProfitTracker tracker = new ProfitTracker();
    public static final TimerBook timers = new TimerBook();
    public static long balance = -1, startBalance = -1;
    public static volatile boolean openGuiRequested;
}
