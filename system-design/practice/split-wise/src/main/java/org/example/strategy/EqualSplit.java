package org.example.strategy;

import org.example.entities.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EqualSplit implements Split {

    @Override
    public boolean validate(long totalCents, List<User> participants) {
        return participants != null && !participants.isEmpty() && totalCents > 0;
    }

    @Override
    public Map<User, Long> computeShares(long totalCents, List<User> participants) {
        int n = participants.size();
        long base = totalCents / n;
        long remainder = totalCents - base * n;
        Map<User, Long> shares = new LinkedHashMap<>();
        int i = 0;
        for (User u : participants) {
            shares.put(u, base + (i < remainder ? 1 : 0));
            i++;
        }
        return shares;
    }
}
