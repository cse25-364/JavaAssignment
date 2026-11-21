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
import javafx.application.Application;
import javafx.scene.*;
import javafx.stage.*;

/**
 * Entry point of the JavaFX application.
 *
 * TEMPORARY WIRING: the methods below connect the screens (bank.view) to the core model (bank.model)
 * so the GUI can be tried out now. In the Controller step this logic moves into controller classes
 * (LoginController, AccountController, ...) and the views will talk only to those controllers.
 */
public class App extends Application {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Bank bank = new Bank("Demo Bank", "Gaborone Main");
    private Customer currentCustomer;
    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        seedDemoData();
        stage.setTitle("Banking System");
        stage.setScene(new Scene(buildLogin(), 960, 620));
        stage.show();
    }

    // ------------------------------------------------------------------ screens

    private Parent buildLogin() {
        LoginView view = new LoginView();
        view.setOnLogin(() -> {
            Optional<Customer> customer = bank.authenticate(view.getUsername(), view.getPassword());
            if (customer.isPresent()) {
                currentCustomer = customer.get();
                setRoot(buildAccounts());
            } else {
                view.showError("Invalid username or password.");
                view.clearPassword();
            }
        });
        view.setOnRegister(() -> setRoot(buildRegister()));
        return view;
    }

    private Parent buildRegister() {
        RegisterView view = new RegisterView();
        view.setOnRegister(() -> {
            try {
                Customer customer = new Customer(view.getCustomerId(), view.getFirstName(), view.getSurname(),
                        view.getAddress(), view.getPhone(), view.getUsername(), view.getPassword());
                bank.registerCustomer(customer);
                view.clearForm();
                view.showSuccess("Customer registered. You can now log in.");
            } catch (IllegalArgumentException ex) {
                view.showError(ex.getMessage());
            }
        });
        view.setOnBack(() -> setRoot(buildLogin()));
        return view;
    }

    private Parent buildAccounts() {
        AccountView view = new AccountView();
        view.setWelcome("Welcome, " + currentCustomer.getFirstName() + " " + currentCustomer.getSurname());

        view.setOnAccountSelected(() -> showSelectedAccount(view));
        view.setOnDeposit(() -> {
            Account account = selectedAccount(view);
            if (account == null) {
                view.showError("Select an account first.");
                return;
            }
            try {
                double amount = parseAmount(view.getAmountText());
                account.deposit(amount);
                view.clearAmount();
                refreshAccounts(view);
                view.showMessage("Deposit successful.");
            } catch (IllegalArgumentException ex) {
                view.showError(ex.getMessage());
            }
        });
        view.setOnWithdraw(() -> {
            Account account = selectedAccount(view);
            if (account == null) {
                view.showError("Select an account first.");
                return;
            }
            if (!(account instanceof Withdrawable withdrawable)) {
                view.showError("A " + account.getAccountType() + " account does not allow withdrawals.");
                return;
            }
            try {
                double amount = parseAmount(view.getAmountText());
                if (withdrawable.withdraw(amount)) {
                    view.clearAmount();
                    refreshAccounts(view);
                    view.showMessage("Withdrawal successful.");
                } else {
                    view.showError("The amount must be greater than zero and not more than the balance.");
                }
            } catch (IllegalArgumentException ex) {
                view.showError(ex.getMessage());
            }
        });
        view.setOnOpenAccount(() -> showOpenAccountDialog(view));
        view.setOnLogout(() -> {
            currentCustomer = null;
            setRoot(buildLogin());
        });

        refreshAccounts(view);
        return view;
    }

    private void showOpenAccountDialog(AccountView parentView) {
        Stage dialog = new Stage();
        dialog.initOwner(stage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Open account");

        OpenAccountView view = new OpenAccountView();
        view.setOnCancel(dialog::close);
        view.setOnOpen(() -> {
            String type = view.getSelectedType();
            if (type == null) {
                view.showError("Choose an account type.");
                return;
            }
            try {
                switch (type) {
                    case OpenAccountView.SAVINGS -> bank.openSavingsAccount(currentCustomer);
                    case OpenAccountView.INVESTMENT ->
                            bank.openInvestmentAccount(currentCustomer, parseAmount(view.getInitialDepositText()));
                    case OpenAccountView.CHEQUE -> bank.openChequeAccount(currentCustomer,
                            view.getEmployerName(), view.getEmployerAddress());
                    default -> throw new IllegalArgumentException("Choose an account type.");
                }
                dialog.close();
                refreshAccounts(parentView);
                parentView.selectAccount(currentCustomer.getAccounts().size() - 1);
                parentView.showMessage("Account opened.");
            } catch (IllegalArgumentException ex) {
                view.showError(ex.getMessage());
            }
        });

        dialog.setScene(new Scene(view, 360, 460));
        dialog.showAndWait();
    }

    // ------------------------------------------------------------------ helpers

    private void setRoot(Parent root) {
        stage.getScene().setRoot(root);
    }

    private Account selectedAccount(AccountView view) {
        int index = view.getSelectedAccountIndex();
        List<Account> accounts = currentCustomer.getAccounts();
        return (index >= 0 && index < accounts.size()) ? accounts.get(index) : null;
    }

    private void refreshAccounts(AccountView view) {
        int previous = view.getSelectedAccountIndex();
        List<String> summaries = new ArrayList<>();
        for (Account account : currentCustomer.getAccounts()) {
            summaries.add(account.getAccountType() + "  -  " + account.getAccountNumber());
        }
        view.setAccounts(summaries);
        if (summaries.isEmpty()) {
            view.clearAccountDetails();
            return;
        }
        int index = (previous >= 0 && previous < summaries.size()) ? previous : 0;
        view.selectAccount(index);
        showSelectedAccount(view);
    }

    private void showSelectedAccount(AccountView view) {
        Account account = selectedAccount(view);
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

    private static double parseAmount(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid amount, for example 250.00");
        }
    }

    /** Demo customers so the screens have something to show. Remove when the database is added. */
    private void seedDemoData() {
        Customer thabo = new Customer("C001", "Thabo", "Molefe", "Plot 123, Kopong", "71234567", "thabo", "Passw0rd!");
        bank.registerCustomer(thabo);
        bank.openSavingsAccount(thabo).deposit(1500.00);
        bank.openInvestmentAccount(thabo, 1000.00);

        Customer neo = new Customer("C002", "Neo", "Kgosi", "Plot 45, Mogoditshane", "72345678", "neo", "Passw0rd!");
        bank.registerCustomer(neo);
        bank.openChequeAccount(neo, "Acme Holdings", "Plot 9, Gaborone").deposit(8000.00);
    }
}

