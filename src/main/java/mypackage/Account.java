package mypackage;

import java.util.*;

/** Abstract base class of all accounts. An account cannot exist without an owning customer. */
public abstract class Account {
    private final String accountNumber;
    private final String branch;
    private final Customer owner;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, String branch, Customer owner) {
        if (owner == null) {
            throw new IllegalArgumentException("An account must be held by a customer.");
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("An account number is required.");
        }
        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("Please enter the branch.");
        }
        this.accountNumber = accountNumber;
        this.branch = branch.trim();
        this.owner = owner;
    }

    /** Overloaded: deposit with a default description. */
    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    /** Overloaded: deposit with a custom description (for example "Interest"). */
    public void deposit(double amount, String description) {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("The deposit amount must be greater than zero.");
        }
        balance = round2(balance + amount);
        transactions.add(new Transaction(description, round2(amount)));
    }

    /**
     * Removes money from the account. Only subclasses may call it, after checking their own rules.
     * @throws IllegalArgumentException if the amount is not positive or is more than the balance
     */
    protected void debit(double amount, String description) {
        if (!(amount > 0) || Double.isInfinite(amount) || amount > balance) {
            throw new IllegalArgumentException("The amount must be greater than zero and not more than the balance.");
        }
        balance = round2(balance - amount);
        transactions.add(new Transaction(description, -round2(amount)));
    }

    /**
     * Used by AccountDAO when an account is loaded from the database: sets the stored balance and history.
     * Package-private on purpose, so only classes in this package (the DAOs) can call it.
     */
    void restore(double storedBalance, List<Transaction> storedTransactions) {
        this.balance = storedBalance;
        this.transactions.clear();
        this.transactions.addAll(storedTransactions);
    }

    public double getBalance() { return balance; }
    
    public String getAccountNumber() { return accountNumber; }
    
    public String getBranch() { return branch; }
    
    public Customer getOwner() { return owner; }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Each concrete account type names itself. */
    public abstract String getAccountType();

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
