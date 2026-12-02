package mypackage;

import java.util.List;

import javafx.application.Application;
import javafx.scene.*;
import javafx.stage.*;
/**
 * Entry point of the JavaFX application. It opens the database, creates the window and shows the screens.
 * All the logic behind the screens is in the controller classes (LoginController, RegisterController,
 * AccountController, OpenAccountController). App only creates them and swaps the screen on request.
 */
public class App extends Application implements Navigator {
    private final Bank bank = new Bank("Demo Bank", "Gaborone Main");
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private Stage stage;
    private Stage dialog;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        loadOrSeedData();
        stage.setTitle("Banking System");
        stage.setScene(new Scene(loginScreen(), 960, 620));
        stage.show();
    }

    // ------------------------------------------------------------------ Navigator

    @Override
    public void showLogin() {
        setRoot(loginScreen());
    }

    @Override
    public void showRegister() {
        setRoot(new RegisterController(bank, customerDAO, this).getView());
    }

    @Override
    public void showAccounts(Customer customer) {
        setRoot(new AccountController(bank, accountDAO, customer, this).getView());
    }

    @Override
    public void showOpenAccountDialog(OpenAccountView view) {
        dialog = new Stage();
        dialog.initOwner(stage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Open account");
        dialog.setScene(new Scene(view, 360, 460));
        dialog.showAndWait();
    }

    @Override
    public void closeOpenAccountDialog() {
        if (dialog != null) {
            dialog.close();
        }
    }

    // ------------------------------------------------------------------ helpers

    private Parent loginScreen() {
        return new LoginController(bank, this).getView();
    }

    private void setRoot(Parent root) {
        stage.getScene().setRoot(root);
    }

    /**
     * Opens the database. If it already holds customers they are loaded into the bank; the first time
     * (empty database) the 10 sample customers are created and saved.
     */
    private void loadOrSeedData() {
        DatabaseManager.createTables();
        List<Customer> stored = customerDAO.findAll();
        if (stored.isEmpty()) {
            SampleData.create(bank);
            for (Customer customer : bank.getCustomers()) {
                customerDAO.save(customer);
                for (Account account : customer.getAccounts()) {
                    accountDAO.save(account);
                }
            }
        } else {
            bank.loadCustomers(stored);
        }
    }
}
