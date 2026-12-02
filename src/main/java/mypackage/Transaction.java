package mypackage;

import java.time.LocalDateTime;

/** One deposit, withdrawal or interest payment on an account. */
public class Transaction {
    private final String type;
    private final double amount;
    private final LocalDateTime date;

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.date = LocalDateTime.now();
    }

    /** Used when loading a stored transaction from the database. */
    public Transaction(String type, double amount, LocalDateTime date) {
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public String getType() { 
        return type; 
    }

    /** Positive for money in, negative for money out. */
    public double getAmount() { 
        return amount; 
    }

    public LocalDateTime getDate() {
        return date;
    }
}
