package org.example.utils;

import static java.time.temporal.ChronoUnit.MINUTES;

// Billable hours, computed in exactly one place.
//
// Truncate the stay to whole minutes, then round up to the next hour, with a
// one-hour minimum. Keeping fractional minutes and rounding up -- as two of
// these listings used to -- bills an extra hour for a single millisecond past
// the hour boundary.
//
// The fee and the receipt both call this, so the hours printed are always the
// hours charged.
public final class ParkingTime {
    private ParkingTime() {}

    public static long billableHours (java.time.LocalDateTime entry, java.time.LocalDateTime exit) {
        long minutes = MINUTES.between(entry, exit);
        if (minutes < 0) minutes = 0;
        long hours = (minutes + 59) / 60;
        return hours == 0 ? 1 : hours;   // minimum one hour
    }
}
