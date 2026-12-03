package mypackage;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Boundary class: form for opening a Savings, Investment or Cheque account. No business logic. */
public class OpenAccountView extends VBox {
    public static final String SAVINGS = "Savings";
    public static final String INVESTMENT = "Investment";
    public static final String CHEQUE = "Cheque";

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField branchField = new TextField();
    private final TextField depositField = new TextField();
    private final TextField employerField = new TextField();
    private final TextField employerStreetField = new TextField();
    private final TextField employerPlotField = new TextField();
    private final TextField employerPoBoxField = new TextField();
    private final TextField employerTownField = new TextField();
    private final Button openButton = new Button("Open account");
    private final Button cancelButton = new Button("Cancel");
    private final Label errorLabel = new Label();

    public OpenAccountView() {
        setSpacing(12);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Open a new account");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1F3864;");

        typeBox.getItems().addAll(SAVINGS, INVESTMENT, CHEQUE);
        typeBox.setPromptText("Choose the account type");
        typeBox.setPrefWidth(260);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(9);
        addRow(form, 0, "Account type", typeBox);
        addRow(form, 1, "Branch", branchField);
        addRow(form, 2, "Initial deposit (Investment)", depositField);
        addRow(form, 3, "Employer name (Cheque)", employerField);
        addRow(form, 4, "Employer street", employerStreetField);
        addRow(form, 5, "Employer plot number", employerPlotField);
        addRow(form, 6, "Employer P O Box (optional)", employerPoBoxField);
        addRow(form, 7, "Employer town", employerTownField);

        depositField.setDisable(true);
        setChequeFieldsDisabled(true);

        // Only the fields that belong to the chosen type are enabled (presentation behaviour only).
        typeBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            depositField.setDisable(!INVESTMENT.equals(newValue));
            setChequeFieldsDisabled(!CHEQUE.equals(newValue));
            errorLabel.setText("");
        });

        openButton.setDefaultButton(true);
        openButton.setStyle("-fx-background-color: #2F5496; -fx-text-fill: white; -fx-font-weight: bold;");
        HBox buttons = new HBox(12, openButton, cancelButton);

        errorLabel.setStyle("-fx-text-fill: #B3261E;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(440);

        getChildren().addAll(title, form, buttons, errorLabel);
    }

    private void addRow(GridPane grid, int row, String label, Control field) {
        Label l = new Label(label);
        l.setMinWidth(180);
        field.setPrefWidth(240);
        grid.add(l, 0, row);
        grid.add(field, 1, row);
    }

    private void setChequeFieldsDisabled(boolean disabled) {
        employerField.setDisable(disabled);
        employerStreetField.setDisable(disabled);
        employerPlotField.setDisable(disabled);
        employerPoBoxField.setDisable(disabled);
        employerTownField.setDisable(disabled);
    }

    public String getSelectedType() { return typeBox.getValue(); }
    public String getBranch() { return branchField.getText(); }
    public String getInitialDepositText() { return depositField.getText(); }
    public String getEmployerName() { return employerField.getText(); }
    public String getEmployerStreet() { return employerStreetField.getText(); }
    public String getEmployerPlotNumberText() { return employerPlotField.getText(); }
    public String getEmployerPoBox() { return employerPoBoxField.getText(); }
    public String getEmployerTown() { return employerTownField.getText(); }

    public void setOnOpen(Runnable action) { openButton.setOnAction(e -> action.run()); }
    public void setOnCancel(Runnable action) { cancelButton.setOnAction(e -> action.run()); }

    public void showError(String message) { errorLabel.setText(message); }
}
