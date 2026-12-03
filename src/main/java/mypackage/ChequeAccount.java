package mypackage;

/** Used for salaries. Allows deposits and withdrawals, pays no interest, needs the employer details. */
public class ChequeAccount extends Account implements Withdrawable {
    private final String employerName;
    private final Address employerAddress;

    public ChequeAccount(String accountNumber, String branch, Customer owner,
                         String employerName, Address employerAddress) {
        super(accountNumber, branch, owner);
        if (employerName == null || employerName.isBlank() || employerAddress == null) {
            throw new IllegalArgumentException("A Cheque account needs the employer name and the employer address.");
        }
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress;
    }

    @Override
    public String getAccountType() { return "Cheque"; }

    @Override
    public boolean withdraw(double amount) {
        if (!(amount > 0) || Double.isInfinite(amount) || amount > getBalance()) {
            return false;
        }
        debit(amount, "Withdrawal");
        return true;
    }

    public String getEmployerName() { return employerName; }
    
    public Address getEmployerAddress() { return employerAddress; }
}
