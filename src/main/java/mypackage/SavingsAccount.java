package mypackage;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author me
 */
/** Earns 0.05% monthly interest. Does not implement Withdrawable, so withdrawals are impossible. */
public class SavingsAccount extends Account implements InterestBearing {
    private static final double INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String branch, Customer owner) {
        //Passes the details to Account
        super(accountNumber, branch, owner);
    }

    @Override
    public String getAccountType() { 
        return "Savings";
    }

    @Override
    public double calculateInterest() { 
        return round2(getBalance() * INTEREST_RATE); 
    }

    @Override
    public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            deposit(interest, "Interest");
        }
    }
}
