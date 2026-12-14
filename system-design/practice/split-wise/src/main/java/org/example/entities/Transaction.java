package org.example.entities;

import org.example.utils.Money;

// A simple value object representing a settlement - one user pays another a specific amount. Used as the output of debt simplification.
public class Transaction {
    private final User from;
    private final User to;
    private final long amountCents;

    public Transaction(User from, User to, long amountCents) {
        this.from = from;
        this.to = to;
        this.amountCents = amountCents;
    }

    public User getFrom() { return from; }
    public User getTo() { return to; }
    public long getAmountCents() { return amountCents; }

    @Override
    public String toString() {
        return from.getName() + " pays " + to.getName() + ": $" + Money.format(amountCents);
    }
}
