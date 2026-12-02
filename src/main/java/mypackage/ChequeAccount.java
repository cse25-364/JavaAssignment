package mypackage;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author me
 */
/** Used for salaries. Allows deposits and withdrawals, pays no interest, needs employer details. */
public class ChequeAccount extends Account implements Withdrawable {
    private final String employerName;
    private final String employerAddress;

    public ChequeAccount(String accountNumber, String branch, Customer owner,
                         String employerName, String employerAddress) {
        super(accountNumber, branch, owner);
        if (employerName == null || employerName.isBlank()
                || employerAddress == null || employerAddress.isBlank()) {
            throw new IllegalArgumentException("A Cheque account needs the employer name and the employer address.");
        }
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
    }

    @Override
    public String getAccountType() { 
        return "Cheque"; 
    }

    @Override
    public boolean withdraw(double amount) {
        return debit(amount, "Withdrawal");
    }

    public String getEmployerName() { 
        return employerName; 
    }
    
    public String getEmployerAddress() { 
        return employerAddress; 
    }
}
