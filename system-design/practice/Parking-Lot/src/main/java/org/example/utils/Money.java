package org.example.utils;

// Money is held as a whole number of paise -- never as a double, which cannot
// represent 0.10 exactly. The weekend surcharge is an integer percentage rather
// than a double multiplier, so the rounding rule is written down.
public final class Money {
    private Money() {}
    public static final long PAISE_PER_RUPEE = 100L;
    public static long rupees(long r) { return r * PAISE_PER_RUPEE; }
    /** Scale paise by a percentage, rounding half up to the nearest paisa. */
    public static long percent(long paise, long pct) { return (paise * pct + 50) / 100; }
    public static String format(long paise) {
        long a = Math.abs(paise);
        return (paise < 0 ? "-" : "") + (a / PAISE_PER_RUPEE)
                + String.format(".%02d", a % PAISE_PER_RUPEE);
    }
}