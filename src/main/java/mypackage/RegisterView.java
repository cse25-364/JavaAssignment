package mypackage;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Boundary class: customer registration form (used by the bank administrator). No business logic. */
public class RegisterView extends VBox {
    private final TextField customerIdField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField surnameField = new TextField();
    private final TextField streetField = new TextField();
    private final TextField plotNumberField = new TextField();
    private final TextField poBoxField = new TextField();
    private final TextField townField = new TextField();
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button registerButton = new Button("Register customer");
    private final Button backButton = new Button("Back to login");
    private final Label messageLabel = new Label();

    public RegisterView() {
        setAlignment(Pos.TOP_CENTER);
        setSpacing(14);
        setPadding(new Insets(24));

        Label title = new Label("Register a new customer");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1F3864;");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(9);
        form.setAlignment(Pos.CENTER);
        addRow(form, 0, "Customer ID", customerIdField);
        addRow(form, 1, "First name", firstNameField);
        addRow(form, 2, "Surname", surnameField);
        addRow(form, 3, "Street", streetField);
        addRow(form, 4, "Plot number", plotNumberField);
        addRow(form, 5, "P O Box (optional)", poBoxField);
        addRow(form, 6, "Town", townField);
        addRow(form, 7, "Username", usernameField);
        addRow(form, 8, "Password", passwordField);

        registerButton.setDefaultButton(true);
        registerButton.setStyle("-fx-background-color: #2F5496; -fx-text-fill: white; -fx-font-weight: bold;");
        HBox buttons = new HBox(12, registerButton, backButton);
        buttons.setAlignment(Pos.CENTER);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(420);

        getChildren().addAll(title, form, buttons, messageLabel);
    }

    private void addRow(GridPane grid, int row, String label, Control field) {
        Label l = new Label(label);
        l.setMinWidth(130);
        field.setPrefWidth(260);
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    public String getCustomerId() { return customerIdField.getText(); }
    public String getFirstName() { return firstNameField.getText(); }
    public String getSurname() { return surnameField.getText(); }
    public String getStreet() { return streetField.getText(); }
    public String getPlotNumberText() { return plotNumberField.getText(); }
    public String getPoBox() { return poBoxField.getText(); }
    public String getTown() { return townField.getText(); }
    public String getUsername() { return usernameField.getText(); }
    public String getPassword() { return passwordField.getText(); }

    public void setOnRegister(Runnable action) { registerButton.setOnAction(e -> action.run()); }
    public void setOnBack(Runnable action) { backButton.setOnAction(e -> action.run()); }

    public void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: #B3261E;");
        messageLabel.setText(message);
    }

    public void showSuccess(String message) {
        messageLabel.setStyle("-fx-text-fill: #1B7F4B;");
        messageLabel.setText(message);
    }

    public void clearForm() {
        customerIdField.clear();
        firstNameField.clear();
        surnameField.clear();
        streetField.clear();
        plotNumberField.clear();
        poBoxField.clear();
        townField.clear();
        usernameField.clear();
        passwordField.clear();
    }
}
