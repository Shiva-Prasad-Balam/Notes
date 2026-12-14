package org.example.controller;

import org.example.entities.Transaction;
import org.example.entities.User;

import java.util.*;

public class BalanceSheet {
    // balances[A_id][B_id] = amount A owes B (positive means A owes B)
    private final Map<String, Map<String, Long>> balances = new HashMap<>();
    private final Map<String, User> userMap = new HashMap<>();

    public void recordDebt(User from, User to, long amountCents) {
        if (amountCents <= 0 || from.equals(to)) return;
        userMap.putIfAbsent(from.getId(), from);
        userMap.putIfAbsent(to.getId(), to);

        // Net the balances: if to already owes from, reduce that first
        long reverseDebt = getDirectDebt(to.getId(), from.getId());
        if (reverseDebt >= amountCents) {
            setDebt(to.getId(), from.getId(), reverseDebt - amountCents);
        } else {
            setDebt(to.getId(), from.getId(), 0);
            long existing = getDirectDebt(from.getId(), to.getId());
            setDebt(from.getId(), to.getId(), existing + (amountCents - reverseDebt));
        }
    }

    private long getDirectDebt(String fromId, String toId) {
        return balances.getOrDefault(fromId, Collections.emptyMap()).getOrDefault(toId, 0L);
    }

    private void setDebt(String fromId, String toId, long amountCents) {
        balances.computeIfAbsent(fromId, k -> new HashMap<>()).put(toId, amountCents);
    }

    public Map<String, Long> getBalanceForUser(String userId) {
        Map<String, Long> result = new HashMap<>();
        // What this user owes others (negative for them)
        Map<String, Long> owes = balances.getOrDefault(userId, Collections.emptyMap());
        for (Map.Entry<String, Long> e : owes.entrySet()) {
            if (e.getValue() > 0.01) result.put(e.getKey(), -e.getValue());
        }

        // What others owe this user (positive for them)
        for (Map.Entry<String, Map<String, Long>> entry : balances.entrySet()) {
            if (entry.getKey().equals(userId)) continue;
            long amt = entry.getValue().getOrDefault(userId, 0L);
            if (amt > 0.01) result.put(entry.getKey(), amt);
        }
        return result;
    }

    public List<Transaction> simplifyDebts() {
        // Step 1: Compute net balance for each user
        Map<String, Long> netBalance = new HashMap<>();
        for (Map.Entry<String, Map<String, Long>> entry : balances.entrySet()) {
            String fromId = entry.getKey();
            for (Map.Entry<String, Long> debt : entry.getValue().entrySet()) {
                String toId = debt.getKey();
                long amt = debt.getValue();
                if (amt < 0.01) continue;
                netBalance.merge(fromId, -amt, Long::sum);  // from owes, so negative
                netBalance.merge(toId, amt, Long::sum);     // to is owed, so positive
            }
        }

        // Step 2: Separate into creditors (positive) and debtors (negative)
        // Max-heap for creditors, min-heap (max of abs) for debtors
        PriorityQueue<long[]> creditors = new PriorityQueue<>((a, b) -> Long.compare(b[1], a[1]));
        PriorityQueue<long[]> debtors = new PriorityQueue<>((a, b) -> Long.compare(a[1], b[1]));

        List<String> userIds = new ArrayList<>(netBalance.keySet());
        for (String uid : userIds) {
            long bal = netBalance.get(uid);
            // Exact tests against zero. The old 0.01 epsilon was standing in for
            // "close enough to zero", which integer cents make unnecessary.
            if (bal > 0) creditors.offer(new long[]{userIds.indexOf(uid), bal});
            else if (bal < 0) debtors.offer(new long[]{userIds.indexOf(uid), bal});
        }

        // Step 3: Greedy matching
        List<Transaction> transactions = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            long[] creditor = creditors.poll();
            long[] debtor = debtors.poll();

            long settle = Math.min(creditor[1], -debtor[1]);
            User fromUser = userMap.get(userIds.get((int) debtor[0]));
            User toUser = userMap.get(userIds.get((int) creditor[0]));
            transactions.add(new Transaction(fromUser, toUser, settle));

            creditor[1] -= settle;
            debtor[1] += settle;

            if (creditor[1] > 0.01) creditors.offer(creditor);
            if (debtor[1] < -0.01) debtors.offer(debtor);
        }
        return transactions;
    }
}
