package mypackage;

/** Earns 5% monthly interest, allows withdrawals, and needs an opening deposit of at least BWP500.00. */
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    private static final double INTEREST_RATE = 0.05;
    private static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, String branch, Customer owner, double openingDeposit) {
        super(accountNumber, branch, owner);
        if (!(openingDeposit >= MIN_OPENING_DEPOSIT)) {
            throw new IllegalArgumentException("An Investment account needs an opening deposit of at least BWP500.00.");
        }
        deposit(openingDeposit, "Opening deposit");
    }

    /** Used by AccountDAO when loading a stored account: the opening deposit was checked when it was first opened. */
    InvestmentAccount(String accountNumber, String branch, Customer owner) {
        super(accountNumber, branch, owner);
    }

    @Override
    public String getAccountType() { return "Investment"; }

    @Override
    public double calculateInterest() { return round2(getBalance() * INTEREST_RATE); }

    @Override
    public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            deposit(interest, "Interest");
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (!(amount > 0) || Double.isInfinite(amount) || amount > getBalance()) {
            return false;
        }
        debit(amount, "Withdrawal");
        return true;
    }
}
