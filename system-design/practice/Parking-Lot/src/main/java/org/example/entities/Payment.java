package org.example.entities;

import org.example.utils.Money;

import java.time.LocalDateTime;

public class Payment {
    private final Ticket ticket;
    private final long amountPaise;
    private final long hoursParked;
    private final LocalDateTime paidAt;


    public Payment(Ticket ticket, long amountPaise, long hoursParked) {
        this.ticket = ticket;
        this.amountPaise = amountPaise;
        this.hoursParked = hoursParked;
        this.paidAt = LocalDateTime.now();
    }

    public Ticket getTicket() { return ticket; }
    public long getAmountPaise() { return amountPaise; }
    public long getHoursParked() { return hoursParked; }
    public LocalDateTime getPaidAt() { return paidAt; }

    @Override
    public String toString() {
        return "Payment: ₹" + Money.format(amountPaise) + " | " + hoursParked + " hrs | " +
                ticket.getVehicle() + " | Ticket: " + ticket.getId();
    }
}
