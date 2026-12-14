package org.example.entities;

import org.example.strategy.Split;
import org.example.utils.Money;

import java.util.Collections;
import java.util.List;

//An expense records who paid, how much, for what, and how it’s split. It holds a reference to its Split strategy and the list of participants. The expense is immutable once created.
public class Expense {
    private final String id;
    private final long amountCents;
    private final User payer;
    private final String description;
    private final Split splitStrategy;
    private final List<User> participants;

    public Expense(String id, long amountCents, User payer, String description,
                   Split splitStrategy, List<User> participants) {
        this.id = id;
        this.amountCents = amountCents;
        this.payer = payer;
        this.description = description;
        this.splitStrategy = splitStrategy;
        this.participants = Collections.unmodifiableList(participants);
    }

    public String getId() { return id; }
    public long getAmountCents() { return amountCents; }
    public User getPayer() { return payer; }
    public String getDescription() { return description; }
    public Split getSplitStrategy() { return splitStrategy; }
    public List<User> getParticipants() { return participants; }

    @Override
    public String toString() {
        return description + " - $" + Money.format(amountCents) + " paid by " + payer.getName();
    }
}
