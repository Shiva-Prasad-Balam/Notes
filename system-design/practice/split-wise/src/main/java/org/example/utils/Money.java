package org.example.utils;

// Money is held as a whole number of cents -- never as a double, which cannot
// represent 0.01 exactly, so shares stop adding back to the total.
public final class Money {
    private Money() {}
    static final long CENTS_PER_UNIT = 100L;

    public static long units (long u) {
        return u * CENTS_PER_UNIT;
    }

    /** Parse "10.00" into cents, exactly. */
    static long parse(String text) {
        String t = text.trim();
        boolean neg = t.startsWith("-");
        if (neg || t.startsWith("+")) t = t.substring(1);
        int dot = t.indexOf('.');
        long whole = Long.parseLong(dot < 0 ? t : t.substring(0, dot));
        long frac = dot < 0 ? 0 : Long.parseLong((t.substring(dot + 1) + "00").substring(0, 2));
        long v = whole * CENTS_PER_UNIT + frac;
        return neg ? -v : v;
    }

    public static String format (long cents) {
        long a = Math.abs(cents);
        return (cents < 0 ? "-" : "") + (a / CENTS_PER_UNIT)
                + String.format(".%02d", a % CENTS_PER_UNIT);
    }

}
