package mypackage;

/** Plain Java check of the business rules (no test framework needed). Run its main method. */
public class ModelSelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Bank bank = new Bank("Demo Bank");
        Address plot1 = new Address("Mmaphiri Road", 123, "Box 45", "Kopong");
        Customer thabo = new Customer("C001", "Thabo", "Molefe", plot1, "thabo", "Passw0rd!");
        bank.registerCustomer(thabo);

        // Address
        check("Address keeps its four parts", () -> plot1.getStreet().equals("Mmaphiri Road")
                && plot1.getPlotNumber() == 123 && plot1.getPOBox().equals("Box 45") && plot1.getTown().equals("Kopong"));
        check("Address P O Box is optional", () -> new Address("Main Road", 5, null, "Maun").getPOBox().isEmpty());
        check("Address rejects a blank street", () -> throwsIae(() -> new Address(" ", 5, "", "Maun")));
        check("Address rejects a plot number of zero", () -> throwsIae(() -> new Address("Main Road", 0, "", "Maun")));
        check("Address rejects a blank town", () -> throwsIae(() -> new Address("Main Road", 5, "", "")));
        check("Address setters change the value and still validate", () -> {
            Address a = new Address("Main Road", 5, "", "Maun");
            a.setStreet("High Street");
            a.setPlotNumber(8);
            a.setPOBox("Box 2");
            a.setTown("Serowe");
            return a.getStreet().equals("High Street") && a.getPlotNumber() == 8 && a.getPOBox().equals("Box 2")
                    && a.getTown().equals("Serowe") && throwsIae(() -> a.setTown(""));
        });
        check("Customer rejects a missing address", () -> throwsIae(() ->
                new Customer("C050", "A", "B", null, "u50", "abcdef")));

        // Opening rules
        check("Savings opens for a registered customer", () -> bank.openSavingsAccount(thabo, "Gaborone Main") != null);
        check("Investment rejects BWP499.99", () -> throwsIae(() -> bank.openInvestmentAccount(thabo, "Gaborone Main", 499.99)));
        check("Investment accepts BWP500.00", () -> bank.openInvestmentAccount(thabo, "Gaborone Main", 500.00).getBalance() == 500.00);
        Address work = new Address("Queens Road", 9, "Box 1020", "Gaborone");
        check("Cheque rejects missing employer name", () -> throwsIae(() -> bank.openChequeAccount(thabo, "Gaborone Main", "", work)));
        check("Cheque rejects missing employer address", () -> throwsIae(() -> bank.openChequeAccount(thabo, "Gaborone Main", "Acme Ltd", null)));
        check("Cheque opens with employer details", () -> bank.openChequeAccount(thabo, "Gaborone Main", "Acme Ltd", work) != null);
        check("Customer can hold all three account types", () -> thabo.getAccounts().size() == 3);
        check("An account needs a branch", () -> throwsIae(() -> bank.openSavingsAccount(thabo, " ")));
        Customer stranger = new Customer("C999", "Ann", "Doe", plot1, "ann", "secret1");
        check("Unregistered customer cannot open an account", () -> throwsIae(() -> bank.openSavingsAccount(stranger, "Main")));
        check("Account without owner is rejected", () -> throwsIae(() -> new SavingsAccount("1", "B", null)));

        SavingsAccount savings = (SavingsAccount) thabo.getAccounts().get(0);
        InvestmentAccount invest = (InvestmentAccount) thabo.getAccounts().get(1);
        ChequeAccount cheque = (ChequeAccount) thabo.getAccounts().get(2);
        check("Cheque account keeps the employer address", () -> cheque.getEmployerAddress() == work
                && cheque.getEmployerName().equals("Acme Ltd"));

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
                bank.registerCustomer(new Customer("C002", "Tim", "Ng", plot1, "thabo", "abcdef"))));
        check("Short password rejected", () -> throwsIae(() ->
                new Customer("C003", "A", "B", plot1, "u3", "123")));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static double round(double v) { return Math.round(v * 100.0) / 100.0; }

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
