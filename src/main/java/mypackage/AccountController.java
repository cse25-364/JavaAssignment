/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller for the customer's main screen: shows the accounts and their history, and handles deposit,
 * withdraw, open account and log out. It is the only class that connects AccountView to the model and the DAOs.
 */
public class AccountController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Bank bank;
    private final AccountDAO accountDAO;
    private final Customer customer;
    private final Navigator navigator;
    private final AccountView view = new AccountView();

    public AccountController(Bank bank, AccountDAO accountDAO, Customer customer, Navigator navigator) {
        this.bank = bank;
        this.accountDAO = accountDAO;
        this.customer = customer;
        this.navigator = navigator;

        view.setWelcome("Welcome, " + customer.getFirstName() + " " + customer.getSurname());
        view.setOnAccountSelected(this::showSelectedAccount);
        view.setOnDeposit(this::handleDeposit);
        view.setOnWithdraw(this::handleWithdraw);
        view.setOnOpenAccount(this::handleOpenAccount);
        view.setOnLogout(navigator::showLogin);
        refreshAccounts();
    }

    public AccountView getView() {
        return view;
    }

    // ------------------------------------------------------------------ actions

    private void handleDeposit() {
        Account account = selectedAccount();
        if (account == null) {
            view.showError("Select an account first.");
            return;
        }
        try {
            double amount = InputParser.parseAmount(view.getAmountText());
            account.deposit(amount);
            accountDAO.save(account);
            view.clearAmount();
            refreshAccounts();
            view.showMessage("Deposit successful.");
        } catch (IllegalArgumentException | DatabaseException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        Account account = selectedAccount();
        if (account == null) {
            view.showError("Select an account first.");
            return;
        }
        if (!(account instanceof Withdrawable withdrawable)) {
            view.showError("A " + account.getAccountType() + " account does not allow withdrawals.");
            return;
        }
        try {
            double amount = InputParser.parseAmount(view.getAmountText());
            if (withdrawable.withdraw(amount)) {
                accountDAO.save(account);
                view.clearAmount();
                refreshAccounts();
                view.showMessage("Withdrawal successful.");
            } else {
                view.showError("The amount must be greater than zero and not more than the balance.");
            }
        } catch (IllegalArgumentException | DatabaseException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void handleOpenAccount() {
        new OpenAccountController(bank, accountDAO, customer, navigator, this::onAccountOpened).show();
    }

    private void onAccountOpened() {
        refreshAccounts();
        view.selectAccount(customer.getAccounts().size() - 1);
        view.showMessage("Account opened.");
    }

    // ------------------------------------------------------------------ keeping the screen up to date

    private Account selectedAccount() {
        int index = view.getSelectedAccountIndex();
        List<Account> accounts = customer.getAccounts();
        return (index >= 0 && index < accounts.size()) ? accounts.get(index) : null;
    }

    private void refreshAccounts() {
        int previous = view.getSelectedAccountIndex();
        List<String> summaries = new ArrayList<>();
        for (Account account : customer.getAccounts()) {
            summaries.add(account.getAccountType() + "  -  " + account.getAccountNumber());
        }
        view.setAccounts(summaries);
        if (summaries.isEmpty()) {
            view.clearAccountDetails();
            return;
        }
        int index = (previous >= 0 && previous < summaries.size()) ? previous : 0;
        view.selectAccount(index);
        showSelectedAccount();
    }

    private void showSelectedAccount() {
        Account account = selectedAccount();
        if (account == null) {
            return;
        }
        view.showAccountDetails(account.getAccountType() + " account", account.getAccountNumber(),
                String.format(Locale.US, "BWP %,.2f", account.getBalance()));
        List<TransactionRow> rows = new ArrayList<>();
        List<Transaction> history = account.getTransactions();
        for (int i = history.size() - 1; i >= 0; i--) { // newest first
            Transaction t = history.get(i);
            rows.add(new TransactionRow(t.getDate().format(DATE_FORMAT), t.getType(),
                    String.format(Locale.US, "%+,.2f", t.getAmount())));
        }
        view.setTransactions(rows);
    }
}

