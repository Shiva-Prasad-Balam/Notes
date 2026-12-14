package org.example.strategy;

import org.example.entities.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PercentageSplit implements Split {
    // Whole percentages, summing to 100.
    private final Map<User, Long> percentages;

    public PercentageSplit(Map<User, Long> percentages) {
        this.percentages = percentages;
    }

    @Override
    public boolean validate(long totalCents, List<User> participants) {
        if (percentages == null || percentages.isEmpty()) return false;
        long sum = percentages.values().stream().mapToLong(Long::longValue).sum();
        return sum == 100 && totalCents > 0;
    }

    @Override
    public Map<User, Long> computeShares(long totalCents, List<User> participants) {
        // Floor every share, then hand the leftover cents to the largest
        // remainders. Multiplying a double by a percentage and hoping, as this
        // did before, leaves the shares not summing to the total.
        Map<User, Long> shares = new LinkedHashMap<>();
        Map<User, Long> remainders = new LinkedHashMap<>();
        long allocated = 0;
        for (Map.Entry<User, Long> entry : percentages.entrySet()) {
            long numerator = totalCents * entry.getValue();
            long share = numerator / 100;
            shares.put(entry.getKey(), share);
            remainders.put(entry.getKey(), numerator % 100);
            allocated += share;
        }
        long leftover = totalCents - allocated;
        List<User> byRemainder = new ArrayList<>(remainders.keySet());
        byRemainder.sort((a, b) -> Long.compare(remainders.get(b), remainders.get(a)));
        for (int i = 0; i < leftover; i++) {
            User u = byRemainder.get(i % byRemainder.size());
            shares.put(u, shares.get(u) + 1);
        }
        return shares;
    }
}
