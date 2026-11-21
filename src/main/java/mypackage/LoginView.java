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
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Boundary class: shows the login screen and collects the username and password. No business logic. */
public class LoginView extends VBox {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("Log in");
    private final Button registerButton = new Button("Register a new customer");
    private final Label errorLabel = new Label();

    public LoginView() {
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(40));

        Label title = new Label("Banking System");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1F3864;");
        Label subtitle = new Label("Please log in to manage your accounts");
        subtitle.setStyle("-fx-text-fill: #595959;");

        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(280);
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(280);

        loginButton.setDefaultButton(true);
        loginButton.setPrefWidth(280);
        loginButton.setStyle("-fx-background-color: #2F5496; -fx-text-fill: white; -fx-font-weight: bold;");
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #2F5496; -fx-underline: true;");

        errorLabel.setStyle("-fx-text-fill: #B3261E;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(280);

        getChildren().addAll(title, subtitle, usernameField, passwordField, loginButton, errorLabel, registerButton);
    }

    public String getUsername() { return usernameField.getText().trim(); }
    public String getPassword() { return passwordField.getText(); }

    public void setOnLogin(Runnable action) { loginButton.setOnAction(e -> action.run()); }
    public void setOnRegister(Runnable action) { registerButton.setOnAction(e -> action.run()); }

    public void showError(String message) { errorLabel.setText(message); }

    public void clearPassword() { passwordField.clear(); }
}

