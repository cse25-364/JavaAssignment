package mypackage;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author me
 */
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

    public String getType() { return type; }

    /** Positive for money in, negative for money out. */
    public double getAmount() { return amount; }

    public LocalDateTime getDate() { return date; }
}
