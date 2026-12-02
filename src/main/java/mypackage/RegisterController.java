/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

/** Controller for the registration screen: creates the customer, registers it with the Bank and saves it. */
public class RegisterController {
    private final Bank bank;
    private final CustomerDAO customerDAO;
    private final RegisterView view = new RegisterView();

    public RegisterController(Bank bank, CustomerDAO customerDAO, Navigator navigator) {
        this.bank = bank;
        this.customerDAO = customerDAO;
        view.setOnRegister(this::handleRegister);
        view.setOnBack(navigator::showLogin);
    }

    public RegisterView getView() {
        return view;
    }

    private void handleRegister() {
        try {
            Customer customer = new Customer(view.getCustomerId(), view.getFirstName(), view.getSurname(),
                    view.getAddress(), view.getPhone(), view.getUsername(), view.getPassword());
            bank.registerCustomer(customer);
            customerDAO.save(customer);
            view.clearForm();
            view.showSuccess("Customer registered. You can now log in.");
        } catch (IllegalArgumentException | DatabaseException ex) {
            view.showError(ex.getMessage());
        }
    }
}

