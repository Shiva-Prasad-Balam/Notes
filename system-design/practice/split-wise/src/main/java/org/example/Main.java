package org.example;

import org.example.controller.ExpenseManager;
import org.example.entities.Expense;
import org.example.entities.Transaction;
import org.example.entities.User;
import org.example.observer.BalanceObserver;
import org.example.strategy.EqualSplit;
import org.example.strategy.ExactSplit;
import org.example.strategy.PercentageSplit;
import org.example.utils.Money;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main (String[] args) {

        System.out.println("══════ SPLITWISE DEMO ══════\n");

        ExpenseManager manager = new ExpenseManager();
        manager.addObserver(new BalanceObserver() {
            public void onExpenseAdded(Expense e) {
                System.out.println("  📝 Expense added: " + e);
            }
            public void onBalanceChanged(String uid, long balCents) {}
        });

        // Create users
        User alice = new User("u1", "Alice", "alice@email.com");
        User bob = new User("u2", "Bob", "bob@email.com");
        User charlie = new User("u3", "Charlie", "charlie@email.com");
        User diana = new User("u4", "Diana", "diana@email.com");

        manager.addUser(alice);
        manager.addUser(bob);
        manager.addUser(charlie);
        manager.addUser(diana);

        // Create a trip group
        manager.createGroup("g1", "Goa Trip",
                Arrays.asList(alice, bob, charlie, diana));
        System.out.println("Group created: Goa Trip\n");

        // --- EQUAL SPLIT ---
        System.out.println("--- Equal Split: Dinner $240 paid by Alice ---");
        manager.addExpense("e1", Money.units(240), alice, "Dinner",
                new EqualSplit(),
                Arrays.asList(alice, bob, charlie, diana), "g1");

        // --- EXACT SPLIT ---
        System.out.println("\n--- Exact Split: Shopping $500 paid by Bob ---");
        Map<User, Long> exactAmounts = new LinkedHashMap<>();
        exactAmounts.put(alice, Money.units(100));
        exactAmounts.put(bob, Money.units(200));
        exactAmounts.put(charlie, Money.units(50));
        exactAmounts.put(diana, Money.units(150));
        manager.addExpense("e2", Money.units(500), bob, "Shopping",
                new ExactSplit(exactAmounts),
                Arrays.asList(alice, bob, charlie, diana), "g1");

        // --- PERCENTAGE SPLIT ---
        System.out.println("\n--- Percentage Split: Hotel $1000 paid by Charlie ---");
        Map<User, Long> percentages = new LinkedHashMap<>();
        percentages.put(alice, 30L);
        percentages.put(bob, 30L);
        percentages.put(charlie, 20L);
        percentages.put(diana, 20L);
        manager.addExpense("e3", Money.units(1000), charlie, "Hotel",
                new PercentageSplit(percentages),
                Arrays.asList(alice, bob, charlie, diana), "g1");

        // --- BALANCES ---
        System.out.println("\n--- Balances ---");
        for (User u : Arrays.asList(alice, bob, charlie, diana)) {
            Map<String, Long> bal = manager.getBalance(u.getId());
            System.out.println("  " + u.getName() + ":");
            for (Map.Entry<String, Long> e : bal.entrySet()) {
                String label = e.getValue() > 0 ? "is owed" : "owes";
                System.out.println("    " + label + " $"
                        + Money.format(Math.abs(e.getValue())) + " (user " + e.getKey() + ")");
            }
        }


        // --- SIMPLIFY DEBTS ---
        System.out.println("\n--- Simplified Debts (Minimum Transactions) ---");
        List<Transaction> simplified = manager.simplifyDebts();
        for (Transaction t : simplified) {
            System.out.println("  " + t);
        }
        System.out.println("  Total transactions: " + simplified.size());

        System.out.println("\n══════ DONE ══════");
    }
}