package org.example.strategy;

import org.example.entities.User;

import java.util.List;
import java.util.Map;

//This is the strategy interface that defines how an expense is divided among participants. EqualSplit, ExactSplit, and PercentageSplit are three implementations - but you could add WeightedSplit or ShareSplit without touching any existing code.
public interface Split {

    boolean validate(long totalCents, List<User> participants);

    /** Shares in cents. They must sum exactly to totalCents. */
    Map<User, Long> computeShares(long totalCents, List<User> participants);
}
