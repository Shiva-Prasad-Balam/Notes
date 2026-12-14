package org.example.entities;


//User is an immutable value object representing a person in the system. Equality is based on id so the same user across different groups is recognized as identical.

public class User {
    private final String id;
    private final String name;
    private final String email;

    public User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override
    public String toString() { return name + " (" + id + ")"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return id.equals(((User) o).id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}

/*import java.util.*;

public class User {
    private final String id;
    private final String name;
    private Map<User, List<Debt>> debts;
    private Set<User> usersOwesToThis;

    public User(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.debts = new HashMap<>();
        this.usersOwesToThis = new HashSet<>();
    }

    public void addDebt(User participant, Debt debt) {
        debts.computeIfAbsent(participant, k -> new ArrayList<>()).add(debt);
        participant.usersOwesToThis.add(this);
    }

    public void settleDebt(User participant, double amount) {
        List<Debt> participantDebts = debts.get(participant);
        if (participantDebts != null) {
            Iterator<Debt> iterator = participantDebts.iterator();
            while (iterator.hasNext()) {
                Debt debt = iterator.next();
                if (debt.getAmount() <= amount) {
                    amount -= debt.getAmount();
                    iterator.remove();
                } else {
                    debt = new Debt(debt.getAmount() - amount, debt.getReason());
                    participantDebts.set(participantDebts.indexOf(debt), debt);
                    amount = 0;
                }
                if (amount == 0) break;
            }
            if (participantDebts.isEmpty()) {
                debts.remove(participant);
                participant.usersOwesToThis.remove(this);
            }
        }
    }

    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void displayDebts() {
        System.out.println("Debts for " + name + ":");
        for (Map.Entry<User, List<Debt>> entry : debts.entrySet()) {
            double totalDebt = entry.getValue().stream().mapToDouble(Debt::getAmount).sum();
            System.out.println("  " + entry.getKey().getName() + ": " + totalDebt);
        }
    }
    public void displayUsersOwesToThis() {
        System.out.println("Users who owe money to " + name + ":");
        for (User user : usersOwesToThis) {
            System.out.println("  " + user.getName());
        }
    }
}*/
