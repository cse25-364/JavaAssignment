/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

import java.util.*;

/** Controller for the login screen: checks the credentials with the Bank and moves on to the accounts screen. */
public class LoginController {
    private final Bank bank;
    private final Navigator navigator;
    private final LoginView view = new LoginView();

    public LoginController(Bank bank, Navigator navigator) {
        this.bank = bank;
        this.navigator = navigator;
        view.setOnLogin(this::handleLogin);
        view.setOnRegister(navigator::showRegister);
    }

    public LoginView getView() {
        return view;
    }

    private void handleLogin() {
        Optional<Customer> customer = bank.authenticate(view.getUsername(), view.getPassword());
        if (customer.isPresent()) {
            navigator.showAccounts(customer.get());
        } else {
            view.showError("Invalid username or password.");
            view.clearPassword();
        }
    }
}

