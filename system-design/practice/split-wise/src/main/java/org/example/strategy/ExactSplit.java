package org.example.strategy;

import org.example.entities.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Each participant’s share is specified explicitly. Validation ensures the individual amounts sum exactly to the total expense. This is useful when items have different prices (e.g., everyone ordered different dishes).
public class ExactSplit implements Split {

    private final Map<User, Long> exactCents;

    public ExactSplit(Map<User, Long> exactCents) {
        this.exactCents = exactCents;
    }

    @Override
    public boolean validate(long totalCents, List<User> participants) {
        if (exactCents == null || exactCents.isEmpty()) return false;
        long sum = exactCents.values().stream().mapToLong(Long::longValue).sum();
        // Exact equality, not a tolerance. With cents there is nothing to tolerate.
        return sum == totalCents;
    }

    @Override
    public Map<User, Long> computeShares(long totalCents, List<User> participants) {
        return new LinkedHashMap<>(exactCents);
    }

}
