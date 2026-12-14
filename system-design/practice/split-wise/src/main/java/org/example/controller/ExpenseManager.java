package org.example.controller;

import org.example.entities.Expense;
import org.example.entities.Group;
import org.example.entities.Transaction;
import org.example.entities.User;
import org.example.observer.BalanceObserver;
import org.example.strategy.Split;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

//The single entry point for all operations. It orchestrates user registration, group creation, expense addition, balance queries, and debt simplification. All public methods are thread-safe via ReentrantLock.
//Facade pattern = provide a simplified interface to a complex subsystem. Clients call addExpense() on the manager - they never interact directly with BalanceSheet, Split strategies, or Groups.
public class ExpenseManager {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Group> groups = new HashMap<>();
    private final List<Expense> expenses = new ArrayList<>();
    private final BalanceSheet balanceSheet = new BalanceSheet();
    private final ReentrantLock lock = new ReentrantLock();
    private final List<BalanceObserver> observers = new CopyOnWriteArrayList<>();

    public void addUser(User user) {
        lock.lock();
        try {
            users.put(user.getId(), user);
        } finally { lock.unlock(); }
    }

    public void createGroup(String groupId, String name, List<User> members) {
        lock.lock();
        try {
            Group group = new Group(groupId, name, members);
            groups.put(groupId, group);
            for (User u : members) users.putIfAbsent(u.getId(), u);
        } finally { lock.unlock(); }
    }

    public void addExpense(String expenseId, long amountCents, User payer,
                           String description, Split splitStrategy,
                           List<User> participants, String groupId) {
        // Declared out here so the observers can still see it once the lock
        // has been released.
        Expense expense;
        lock.lock();
        try {
            if (!splitStrategy.validate(amountCents, participants)) {
                throw new IllegalArgumentException("Invalid split: amounts do not match total");
            }
            expense = new Expense(expenseId, amountCents, payer, description,
                    splitStrategy, participants);
            expenses.add(expense);

            if (groupId != null && groups.containsKey(groupId)) {
                groups.get(groupId).addExpense(expense);
            }

            // Compute shares and record debts
            Map<User, Long> shares = splitStrategy.computeShares(amountCents, participants);
            for (Map.Entry<User, Long> entry : shares.entrySet()) {
                User participant = entry.getKey();
                long share = entry.getValue();
                if (!participant.equals(payer) && share > 0) {
                    balanceSheet.recordDebt(participant, payer, share);
                }
            }

        } finally { lock.unlock(); }

        // Observers run outside the lock. They are foreign code -- free to
        // block, throw, or call the manager back -- and none of that should
        // happen holding the balance-sheet lock.
        for (BalanceObserver obs : observers) {
            obs.onExpenseAdded(expense);
        }
    }

    public Map<String, Long> getBalance(String userId) {
        lock.lock();
        try {
            return balanceSheet.getBalanceForUser(userId);
        } finally { lock.unlock(); }
    }

    public List<Transaction> simplifyDebts() {
        lock.lock();
        try {
            return balanceSheet.simplifyDebts();
        } finally { lock.unlock(); }
    }

    public void addObserver(BalanceObserver observer) {
        observers.add(observer);
    }

    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }

    public List<Expense> getAllExpenses() {
        return Collections.unmodifiableList(expenses);
    }
}
