/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */
import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Boundary class: the customer's main screen. It shows the accounts, the selected account's balance and
 * transaction history, and collects an amount for deposits and withdrawals. It works with plain text only
 * and contains no business logic.
 */
public class AccountView extends BorderPane {
    private final Label welcomeLabel = new Label();
    private final Button openAccountButton = new Button("Open account");
    private final Button logoutButton = new Button("Log out");

    private final ListView<String> accountList = new ListView<>();

    private final Label typeLabel = new Label("-");
    private final Label numberLabel = new Label("-");
    private final Label balanceLabel = new Label("-");
    private final TableView<TransactionRow> historyTable = new TableView<>();

    private final TextField amountField = new TextField();
    private final Button depositButton = new Button("Deposit");
    private final Button withdrawButton = new Button("Withdraw");
    private final Label messageLabel = new Label();

    public AccountView() {
        setPadding(new Insets(16));

        // Top bar
        welcomeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1F3864;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, welcomeLabel, spacer, openAccountButton, logoutButton);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 12, 0));
        setTop(top);

        // Left: list of accounts
        Label listTitle = new Label("My accounts");
        listTitle.setStyle("-fx-font-weight: bold;");
        accountList.setPrefWidth(230);
        VBox left = new VBox(8, listTitle, accountList);
        VBox.setVgrow(accountList, Priority.ALWAYS);
        left.setPadding(new Insets(0, 14, 0, 0));
        setLeft(left);

        // Centre: details, history, amount entry
        typeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        balanceLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1B7F4B;");
        VBox details = new VBox(4, typeLabel, numberLabel, balanceLabel);
        details.setPadding(new Insets(10));
        details.setStyle("-fx-background-color: #F2F5FA; -fx-background-radius: 6;");

        TableColumn<TransactionRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().date()));
        dateCol.setPrefWidth(160);
        TableColumn<TransactionRow, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().type()));
        typeCol.setPrefWidth(150);
        TableColumn<TransactionRow, String> amountCol = new TableColumn<>("Amount (BWP)");
        amountCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().amount()));
        amountCol.setPrefWidth(140);
        historyTable.getColumns().addAll(List.of(dateCol, typeCol, amountCol));
        historyTable.setPlaceholder(new Label("No transactions to show"));
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        Label historyTitle = new Label("Transaction history");
        historyTitle.setStyle("-fx-font-weight: bold;");

        amountField.setPromptText("Amount (BWP)");
        amountField.setPrefWidth(160);
        depositButton.setStyle("-fx-background-color: #1B7F4B; -fx-text-fill: white; -fx-font-weight: bold;");
        withdrawButton.setStyle("-fx-background-color: #A15C00; -fx-text-fill: white; -fx-font-weight: bold;");
        HBox actions = new HBox(10, amountField, depositButton, withdrawButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        messageLabel.setWrapText(true);

        VBox centre = new VBox(10, details, historyTitle, historyTable, actions, messageLabel);
        setCenter(centre);
    }

    // ----- display methods (called by the controller) -----

    public void setWelcome(String text) { welcomeLabel.setText(text); }

    public void setAccounts(List<String> summaries) {
        accountList.setItems(FXCollections.observableArrayList(summaries));
    }

    public void selectAccount(int index) { accountList.getSelectionModel().select(index); }

    public int getSelectedAccountIndex() { return accountList.getSelectionModel().getSelectedIndex(); }

    public void showAccountDetails(String type, String number, String balance) {
        typeLabel.setText(type);
        numberLabel.setText("Account number: " + number);
        balanceLabel.setText(balance);
    }

    public void clearAccountDetails() {
        typeLabel.setText("No account selected");
        numberLabel.setText("-");
        balanceLabel.setText("-");
        historyTable.setItems(FXCollections.observableArrayList());
    }

    public void setTransactions(List<TransactionRow> rows) {
        historyTable.setItems(FXCollections.observableArrayList(rows));
    }

    public void showMessage(String message) {
        messageLabel.setStyle("-fx-text-fill: #1B7F4B;");
        messageLabel.setText(message);
    }

    public void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: #B3261E;");
        messageLabel.setText(message);
    }

    // ----- input methods -----

    public String getAmountText() { return amountField.getText(); }

    public void clearAmount() { amountField.clear(); }

    public void setOnAccountSelected(Runnable action) {
        accountList.getSelectionModel().selectedIndexProperty().addListener((obs, oldValue, newValue) -> action.run());
    }

    public void setOnDeposit(Runnable action) { depositButton.setOnAction(e -> action.run()); }
    public void setOnWithdraw(Runnable action) { withdrawButton.setOnAction(e -> action.run()); }
    public void setOnOpenAccount(Runnable action) { openAccountButton.setOnAction(e -> action.run()); }
    public void setOnLogout(Runnable action) { logoutButton.setOnAction(e -> action.run()); }
}

