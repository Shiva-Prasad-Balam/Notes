package org.example.strategy;

import org.example.entities.Ticket;
import org.example.utils.Money;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

/**
 * This wraps any existing strategy and applies a multiplier on weekends.
 * 💡 Decorator pattern = wrap an existing object to add behavior without modifying it. Here we layer “2x on weekends” on top of any base pricing strategy - composable and open for extension. Learn more →
 * This shows how Strategy + Decorator combine: you can do new WeekendPricing(new HourlyPricing()) to get hourly rates that double on Saturdays/Sundays.
 * Double rate on weekends. Delegates to base strategy for calculation.
 * Demonstrates Decorator pattern on top of Strategy.
 */
public class WeekendPricing implements PricingStrategy {
    private final PricingStrategy baseStrategy;
    // 200 means 2x. An integer percentage keeps the rounding rule explicit.
    private final long weekendPercent;

    public WeekendPricing(PricingStrategy baseStrategy, long weekendPercent) {
        this.baseStrategy = baseStrategy;
        this.weekendPercent = weekendPercent;
    }

    public WeekendPricing(PricingStrategy baseStrategy) {
        this(baseStrategy, 200); // default 2x on weekends
    }

    @Override
    public long calculateFee(Ticket ticket, LocalDateTime exitTime) {
        long baseFeePaise = baseStrategy.calculateFee(ticket, exitTime);
        DayOfWeek day = ticket.getEntryTime().getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return Money.percent(baseFeePaise, weekendPercent);
        }
        return baseFeePaise;
    }
}
