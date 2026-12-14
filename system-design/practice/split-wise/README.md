### Designing Splitwise - Expense Splitting System

### Functional Requirements

- Add expenses shared between users with a payer and multiple participants
- Multiple split strategies - EQUAL, EXACT (specify amounts), PERCENTAGE
- Track balances - who owes whom across all expenses
- Simplify debts - minimize the number of transactions needed to settle up
- Group expenses - organize expenses under a group (trip, apartment, etc.)
- Balance summary - show per-user net balance

### Non-Functional Requirements

- Thread-safety - concurrent expense additions must not corrupt balances
- O(n log n) debt simplification - greedy with heaps
- Extensibility - add new split types (SHARE, WEIGHT) without modifying existing code
- Correctness - split amounts must always sum to the total expense amount

### UML class diagram


### How It All Fits Together

- User calls addExpense() on ExpenseManager with amount, payer, participants, and split type
- ExpenseManager delegates to the Split strategy to compute each participant’s share
- Strategy validates the split (amounts sum to total? percentages sum to 100?)
- For each participant (excluding payer): a debt is recorded in the BalanceSheet
- BalanceSheet updates the net balance between payer and each participant
- All registered BalanceObservers are notified of the change
- Lock is released, expense is stored

**When a user triggers debt simplification:**
- BalanceSheet computes the net balance for each user (total owed - total lent)
- Users with positive net balance go into a max-heap (creditors)
- Users with negative net balance go into a min-heap (debtors)
- Greedy: pop the largest creditor and largest debtor, settle the minimum of the two amounts
- Push back any remainder, repeat until both heaps are empty
- Result: the minimum number of transactions to settle all debts


