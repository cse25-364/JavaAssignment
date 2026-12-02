/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

/**
 * How the controllers ask the application to change screens. App implements it, so the controllers
 * never touch the JavaFX window themselves.
 */
public interface Navigator {
    void showLogin();

    void showRegister();

    void showAccounts(Customer customer);

    /** Shows the "open account" form in a pop-up and returns when it has been closed. */
    void showOpenAccountDialog(OpenAccountView view);

    void closeOpenAccountDialog();
}

