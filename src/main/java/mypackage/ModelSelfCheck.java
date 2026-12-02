/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */
/** Plain Java check of the business rules (no test framework needed). Run its main method. */
public class ModelSelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Bank bank = new Bank("Demo Bank", "Gaborone Main");
        Customer thabo = new Customer("C001", "Thabo", "Molefe", "Plot 1, Kopong", "71234567", "thabo", "Passw0rd!");
        bank.registerCustomer(thabo);

        // Opening rules
        check("Savings opens for a registered customer", () -> bank.openSavingsAccount(thabo) != null);
        check("Investment rejects BWP499.99", () -> throwsIae(() -> bank.openInvestmentAccount(thabo, 499.99)));
        check("Investment accepts BWP500.00", () -> bank.openInvestmentAccount(thabo, 500.00).getBalance() == 500.00);
        check("Cheque rejects missing employer", () -> throwsIae(() -> bank.openChequeAccount(thabo, "", "Gaborone")));
        check("Cheque opens with employer details", () -> bank.openChequeAccount(thabo, "Acme Ltd", "Plot 5, Gaborone") != null);
        check("Customer can hold all three account types", () -> thabo.getAccounts().size() == 3);
        Customer stranger = new Customer("C999", "Ann", "Doe", "Somewhere", "70000000", "ann", "secret1");
        check("Unregistered customer cannot open an account", () -> throwsIae(() -> bank.openSavingsAccount(stranger)));
        check("Account without owner is rejected", () -> throwsIae(() -> new SavingsAccount("1", "B", null)));

        SavingsAccount savings = (SavingsAccount) thabo.getAccounts().get(0);
        InvestmentAccount invest = (InvestmentAccount) thabo.getAccounts().get(1);
        ChequeAccount cheque = (ChequeAccount) thabo.getAccounts().get(2);

        // Deposits (including overloading)
        savings.deposit(1000);
        savings.deposit(500, "Gift");
        check("Deposits add to the balance", () -> savings.getBalance() == 1500.00);
        check("Overloaded deposit keeps the description", () -> savings.getTransactions().get(1).getType().equals("Gift"));
        check("Negative deposit rejected", () -> throwsIae(() -> savings.deposit(-5)));
        check("Zero deposit rejected", () -> throwsIae(() -> savings.deposit(0)));

        // Withdrawals
        check("Savings cannot be withdrawn from", () -> !(savings instanceof Withdrawable));
        cheque.deposit(2000);
        check("Cheque withdrawal succeeds", () -> cheque.withdraw(500) && cheque.getBalance() == 1500.00);
        check("Withdrawal above balance fails", () -> !cheque.withdraw(5000) && cheque.getBalance() == 1500.00);
        check("Negative withdrawal fails", () -> !invest.withdraw(-1));
        check("Investment withdrawal succeeds", () -> invest.withdraw(100) && invest.getBalance() == 400.00);
        invest.deposit(600); // back to 1000.00

        // Interest
        double s0 = savings.getBalance();
        double i0 = invest.getBalance();
        double c0 = cheque.getBalance();
        bank.payMonthlyInterest();
        check("Savings earns 0.05% (1500.00 -> +0.75)", () -> savings.getBalance() == round(s0 + 0.75));
        check("Investment earns 5% (1000.00 -> +50.00)", () -> invest.getBalance() == round(i0 + 50.00));
        check("Cheque earns no interest", () -> cheque.getBalance() == c0);
        check("Interest is recorded as a transaction", () ->
                invest.getTransactions().get(invest.getTransactions().size() - 1).getType().equals("Interest"));

        // Polymorphism
        Account[] all = {savings, invest, cheque};
        check("getAccountType is overridden per class", () ->
                all[0].getAccountType().equals("Savings") && all[1].getAccountType().equals("Investment")
                        && all[2].getAccountType().equals("Cheque"));

        // Authentication
        check("Correct login works", () -> bank.authenticate("thabo", "Passw0rd!").isPresent());
        check("Username is not case sensitive", () -> bank.authenticate("THABO", "Passw0rd!").isPresent());
        check("Wrong password fails", () -> bank.authenticate("thabo", "wrong").isEmpty());
        check("Unknown user fails", () -> bank.authenticate("nobody", "Passw0rd!").isEmpty());
        check("Password is not stored as plain text", () -> !thabo.getPasswordHash().contains("Passw0rd!"));
        check("Duplicate username rejected", () -> throwsIae(() ->
                bank.registerCustomer(new Customer("C002", "Tim", "Ng", "X", "71", "thabo", "abcdef"))));
        check("Short password rejected", () -> throwsIae(() ->
                new Customer("C003", "A", "B", "X", "71", "u3", "123")));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static double round(double v) { 
        return Math.round(v * 100.0) / 100.0; 
    }

    private static boolean throwsIae(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void check(String name, java.util.function.BooleanSupplier test) {
        boolean ok;
        try {
            ok = test.getAsBoolean();
        } catch (RuntimeException e) {
            ok = false;
        }
        if (ok) { passed++; } else { failed++; }
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}

