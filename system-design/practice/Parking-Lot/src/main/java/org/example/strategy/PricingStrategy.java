package org.example.strategy;

import org.example.entities.Ticket;

import java.time.LocalDateTime;

public interface PricingStrategy {
    /**
     * Calculate the parking fee for a ticket.
     * @param ticket The parking ticket
     * @param exitTime The time of exit
     * @return Fee amount in paise
     */
    long calculateFee(Ticket ticket, LocalDateTime exitTime);
}
