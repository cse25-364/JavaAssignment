/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Boundary class: form for opening a Savings, Investment or Cheque account. No business logic. */
public class OpenAccountView extends VBox {
    public static final String SAVINGS = "Savings";
    public static final String INVESTMENT = "Investment";
    public static final String CHEQUE = "Cheque";

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField depositField = new TextField();
    private final TextField employerField = new TextField();
    private final TextField employerAddressField = new TextField();
    private final Button openButton = new Button("Open account");
    private final Button cancelButton = new Button("Cancel");
    private final Label errorLabel = new Label();

    public OpenAccountView() {
        setSpacing(12);
        setPadding(new Insets(24));
        setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Open a new account");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1F3864;");

        typeBox.getItems().addAll(SAVINGS, INVESTMENT, CHEQUE);
        typeBox.setPromptText("Choose the account type");
        typeBox.setPrefWidth(300);

        depositField.setPromptText("Initial deposit (BWP)");
        employerField.setPromptText("Employer name");
        employerAddressField.setPromptText("Employer address");
        depositField.setPrefWidth(300);
        employerField.setPrefWidth(300);
        employerAddressField.setPrefWidth(300);
        depositField.setDisable(true);
        employerField.setDisable(true);
        employerAddressField.setDisable(true);

        // Only the fields that belong to the chosen type are enabled (presentation behaviour only).
        typeBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            depositField.setDisable(!INVESTMENT.equals(newValue));
            employerField.setDisable(!CHEQUE.equals(newValue));
            employerAddressField.setDisable(!CHEQUE.equals(newValue));
            errorLabel.setText("");
        });

        openButton.setDefaultButton(true);
        openButton.setStyle("-fx-background-color: #2F5496; -fx-text-fill: white; -fx-font-weight: bold;");
        HBox buttons = new HBox(12, openButton, cancelButton);

        errorLabel.setStyle("-fx-text-fill: #B3261E;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(300);

        getChildren().addAll(title, new Label("Account type"), typeBox, new Label("Investment account"),
                depositField, new Label("Cheque account"), employerField, employerAddressField, buttons, errorLabel);
    }

    public String getSelectedType() { return typeBox.getValue(); }
    public String getInitialDepositText() { return depositField.getText(); }
    public String getEmployerName() { return employerField.getText(); }
    public String getEmployerAddress() { return employerAddressField.getText(); }

    public void setOnOpen(Runnable action) { openButton.setOnAction(e -> action.run()); }
    public void setOnCancel(Runnable action) { cancelButton.setOnAction(e -> action.run()); }

    public void showError(String message) { errorLabel.setText(message); }
}

