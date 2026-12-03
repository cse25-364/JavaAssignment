package mypackage;

import java.sql.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Checks CustomerDAO and AccountDAO against a throw-away in-memory H2 database, so the real data in
 * data/bankdb is never touched. Run the main method; it prints PASS or FAIL for every check.
 */
public class DAOSelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // Must be set before the first connection is opened.
        System.setProperty("bank.db.url", "jdbc:h2:mem:daotest;DB_CLOSE_DELAY=-1");
        DatabaseManager.createTables();

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        Bank bank = new Bank("Test Bank");

        // ================================================================ CustomerDAO
        Customer thabo = new Customer("T001", "Thabo", "Molefe", new Address("Mmaphiri Road", 123, "Box 45", "Kopong"), "thabo", "Passw0rd!");
        bank.registerCustomer(thabo);
        customerDAO.save(thabo);

        check("CustomerDAO.save then findById finds the customer", () -> customerDAO.findById("T001").isPresent());
        check("A loaded customer keeps all its details", () -> {
            Customer c = customerDAO.findById("T001").get();
            return c.getFirstName().equals("Thabo") && c.getSurname().equals("Molefe")
                    && c.getUsername().equals("thabo");
        });
        check("A loaded customer keeps its address (street, plot number, P O Box, town)", () -> {
            Address a = customerDAO.findById("T001").get().getAddress();
            return a.getStreet().equals("Mmaphiri Road") && a.getPlotNumber() == 123
                    && a.getPOBox().equals("Box 45") && a.getTown().equals("Kopong");
        });
        check("A loaded customer's password still verifies", () -> {
            Customer c = customerDAO.findById("T001").get();
            return c.verifyPassword("Passw0rd!") && !c.verifyPassword("wrong");
        });
        check("findById of an unknown ID is empty", () -> customerDAO.findById("NOPE").isEmpty());

        Customer renamed = new Customer("T001", "Thabiso", "Molefe", new Address("Mmaphiri Road", 123, "Box 45", "Kopong"), "thabo", "Passw0rd!");
        customerDAO.save(renamed);
        check("save with an existing ID updates the row instead of adding one", () ->
                customerDAO.findById("T001").get().getFirstName().equals("Thabiso") && customerDAO.findAll().size() == 1);

        // ================================================================ AccountDAO
        Customer neo = new Customer("T002", "Neo", "Kgosi", new Address("Segoditshane Way", 45, "", "Mogoditshane"), "neo", "Passw0rd!");
        bank.registerCustomer(neo);
        customerDAO.save(neo);

        SavingsAccount savings = bank.openSavingsAccount(neo, "Test Branch");
        savings.deposit(1500.00);
        InvestmentAccount invest = bank.openInvestmentAccount(neo, "Test Branch", 1000.00);
        ChequeAccount cheque = bank.openChequeAccount(neo, "Test Branch", "Acme Holdings", new Address("Queens Road", 9, "Box 1020", "Gaborone"));
        cheque.deposit(8000.00);
        accountDAO.save(savings);
        accountDAO.save(invest);
        accountDAO.save(cheque);

        List<Account> loaded = accountDAO.findByCustomer(neo);
        check("findByCustomer returns all 3 accounts", () -> loaded.size() == 3);
        check("Each account is rebuilt as the right class", () ->
                loaded.get(0) instanceof SavingsAccount && loaded.get(1) instanceof InvestmentAccount
                        && loaded.get(2) instanceof ChequeAccount);
        check("Balances are stored correctly", () ->
                loaded.get(0).getBalance() == 1500.00 && loaded.get(1).getBalance() == 1000.00
                        && loaded.get(2).getBalance() == 8000.00);
        check("Cheque employer name and employer address are stored", () -> {
            ChequeAccount c = (ChequeAccount) loaded.get(2);
            Address a = c.getEmployerAddress();
            return c.getEmployerName().equals("Acme Holdings") && a.getStreet().equals("Queens Road")
                    && a.getPlotNumber() == 9 && a.getPOBox().equals("Box 1020") && a.getTown().equals("Gaborone");
        });
        check("The branch of an account is stored", () -> loaded.get(0).getBranch().equals("Test Branch"));
        check("The opening deposit is in the Investment history", () ->
                loaded.get(1).getTransactions().get(0).getType().equals("Opening deposit")
                        && loaded.get(1).getTransactions().get(0).getAmount() == 1000.00);
        check("The stored date of a transaction is kept", () ->
                loaded.get(0).getTransactions().get(0).getDate().truncatedTo(ChronoUnit.SECONDS)
                        .equals(savings.getTransactions().get(0).getDate().truncatedTo(ChronoUnit.SECONDS)));

        accountDAO.save(savings); // saving again must not duplicate the history
        check("Saving an unchanged account twice does not duplicate transactions", () ->
                accountDAO.findByCustomer(neo).get(0).getTransactions().size() == 1);

        check("Withdrawal succeeds on the Investment account", () -> invest.withdraw(250.00));
        accountDAO.save(invest);
        check("A withdrawal is saved as one new negative transaction", () -> {
            Account reloaded = accountDAO.findByCustomer(neo).get(1);
            List<Transaction> history = reloaded.getTransactions();
            return reloaded.getBalance() == 750.00 && history.size() == 2
                    && history.get(1).getType().equals("Withdrawal") && history.get(1).getAmount() == -250.00;
        });

        Account again = accountDAO.findByCustomer(neo).get(1);
        again.deposit(100.00);
        accountDAO.save(again);
        check("A loaded account can carry on: a new deposit is added after the stored history", () -> {
            Account reloaded = accountDAO.findByCustomer(neo).get(1);
            return reloaded.getBalance() == 850.00 && reloaded.getTransactions().size() == 3;
        });

        Customer ghost = new Customer("T999", "Ghost", "User", new Address("Nowhere Road", 1, "", "Nowhere"), "ghost", "Passw0rd!");
        check("An account whose customer is not in the database is rejected", () ->
                throwsDatabaseException(() -> accountDAO.save(new SavingsAccount("9999999", "Test Branch", ghost))));

        // ================================================================ numbering and delete
        Bank fresh = new Bank("Fresh Bank");
        fresh.loadCustomers(customerDAO.findAll());
        check("loadCustomers brings in every stored customer", () -> fresh.getCustomers().size() == 2);
        check("New account numbers continue after the highest stored number", () ->
                Integer.parseInt(fresh.openSavingsAccount(fresh.getCustomers().get(0), "Test Branch").getAccountNumber()) == 1000004);

        accountDAO.delete(savings.getAccountNumber());
        check("AccountDAO.delete removes the account", () -> accountDAO.findByCustomer(neo).size() == 2);
        check("AccountDAO.delete also removes its transactions", () ->
                count("SELECT COUNT(*) FROM transactions WHERE account_number = ?", savings.getAccountNumber()) == 0);

        customerDAO.delete("T002");
        check("CustomerDAO.delete removes the customer", () -> customerDAO.findById("T002").isEmpty());
        check("CustomerDAO.delete also removes their accounts", () ->
                count("SELECT COUNT(*) FROM accounts WHERE customer_id = ?", "T002") == 0);
        check("CustomerDAO.delete also removes their transactions", () ->
                count("SELECT COUNT(*) FROM transactions WHERE account_number = ?", invest.getAccountNumber()) == 0);
        check("Other customers are not affected by a delete", () -> customerDAO.findAll().size() == 1);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static int count(String sql, String value) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Count failed: " + e.getMessage(), e);
        }
    }

    private static boolean throwsDatabaseException(Runnable action) {
        try {
            action.run();
            return false;
        } catch (DatabaseException e) {
            return true;
        }
    }

    private static void check(String name, BooleanSupplier test) {
        boolean ok;
        try {
            ok = test.getAsBoolean();
        } catch (RuntimeException e) {
            ok = false;
            System.out.println("      (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")");
        }
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}
