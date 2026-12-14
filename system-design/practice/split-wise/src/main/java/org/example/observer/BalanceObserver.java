package org.example.observer;

import org.example.entities.Expense;

//Observer interface for balance change notifications. UI components, notification services, or logging can implement this to react when debts change - without the core system knowing about them.
public interface BalanceObserver {

    void onExpenseAdded(Expense expense);
    void onBalanceChanged(String userId, long newNetBalanceCents);

}
