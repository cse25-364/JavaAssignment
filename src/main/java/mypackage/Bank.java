package mypackage;

import java.util.*;

/** The bank: registers customers, opens accounts and pays the monthly interest. */
public class Bank {
    private final String name;
    private final String branch;
    private final List<Customer> customers = new ArrayList<>();
    private int nextAccountNumber = 1000001;

    public Bank(String name, String branch) {
        this.name = name;
        this.branch = branch;
    }

    //Adds a customer, rejecting a duplicate ID or username
    public void registerCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("A customer is required.");
        }
        for (Customer existing : customers) {
            if (existing.getCustomerId().equalsIgnoreCase(customer.getCustomerId())) {
                throw new IllegalArgumentException("That customer ID is already registered.");
            }
            if (existing.getUsername().equalsIgnoreCase(customer.getUsername())) {
                throw new IllegalArgumentException("That username is already taken.");
            }
        }
        customers.add(customer);
    }

    /** Loads customers (with their accounts) read from the database and continues the account numbering. */
    public void loadCustomers(List<Customer> loaded) {
        customers.clear();
        customers.addAll(loaded);
        int highest = 1000000;
        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {
                try {
                    highest = Math.max(highest, Integer.parseInt(account.getAccountNumber()));
                } catch (NumberFormatException ignored) {
                    // account numbers that are not plain numbers do not affect the counter
                }
            }
        }
        nextAccountNumber = highest + 1;
    }

    public Optional<Customer> authenticate(String username, String password) {
        if (username == null) {
            return Optional.empty();
        }
        for (Customer c : customers) {
            if (c.getUsername().equalsIgnoreCase(username.trim()) && c.verifyPassword(password)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    public SavingsAccount openSavingsAccount(Customer customer) {
        requireRegistered(customer);
        SavingsAccount account = new SavingsAccount(newAccountNumber(), branch, customer);
        customer.openAccount(account);
        return account;
    }

    public InvestmentAccount openInvestmentAccount(Customer customer, double openingDeposit) {
        requireRegistered(customer);
        InvestmentAccount account = new InvestmentAccount(newAccountNumber(), branch, customer, openingDeposit);
        customer.openAccount(account);
        return account;
    }

    public ChequeAccount openChequeAccount(Customer customer, String employerName, String employerAddress) {
        requireRegistered(customer);
        ChequeAccount account = new ChequeAccount(newAccountNumber(), branch, customer, employerName, employerAddress);
        customer.openAccount(account);
        return account;
    }

    /** Polymorphism: every InterestBearing account pays interest by its own rule. */
    public void payMonthlyInterest() {
        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {
                if (account instanceof InterestBearing interestBearing) {
                    interestBearing.payInterest();
                }
            }
        }
    }

    public String getName() { 
            return name;
    }
    
    public String getBranch() { 
        return branch;
    }
    
    public List<Customer> getCustomers() { 
        return Collections.unmodifiableList(customers); 
    }

    private void requireRegistered(Customer customer) {
        if (customer == null || !customers.contains(customer)) {
            throw new IllegalArgumentException("Only a registered customer can open an account.");
        }
    }

    private String newAccountNumber() {
        return String.valueOf(nextAccountNumber++);
    }
}
