package mypackage;

import java.sql.*;
import java.util.*;

/** Data access object for customers. All the JDBC code for customers is in this class. */
public class CustomerDAO {
    private static final String COLUMNS =
            "customer_id, first_name, surname, street, plot_number, po_box, town, username, password_hash";

    private final AccountDAO accountDAO = new AccountDAO();

    /** Create or update: saves the customer row (not the accounts, see AccountDAO). */
    public void save(Customer customer) {
        String sql = "MERGE INTO customers (" + COLUMNS + ") KEY (customer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            Address address = customer.getAddress();
            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getSurname());
            ps.setString(4, address.getStreet());
            ps.setInt(5, address.getPlotNumber());
            ps.setString(6, address.getPOBox());
            ps.setString(7, address.getTown());
            ps.setString(8, customer.getUsername());
            ps.setString(9, customer.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save customer " + customer.getCustomerId()
                    + ": " + e.getMessage(), e);
        }
    }

    /** Read: finds one customer, with their accounts, or an empty result. */
    public Optional<Customer> findById(String customerId) {
        String sql = "SELECT " + COLUMNS + " FROM customers WHERE customer_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(withAccounts(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load customer " + customerId + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    /** Read: loads every customer, each with their accounts and transaction history. */
    public List<Customer> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(withAccounts(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load the customers: " + e.getMessage(), e);
        }
        return customers;
    }

    /** Delete: removes a customer and (through ON DELETE CASCADE) their accounts and transactions. */
    public void delete(String customerId) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete customer " + customerId + ": " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- helpers

    private Customer withAccounts(ResultSet rs) throws SQLException {
        Address address = new Address(rs.getString("street"), rs.getInt("plot_number"),
                rs.getString("po_box"), rs.getString("town"));
        Customer customer = Customer.restore(rs.getString("customer_id"), rs.getString("first_name"),
                rs.getString("surname"), address, rs.getString("username"), rs.getString("password_hash"));
        for (Account account : accountDAO.findByCustomer(customer)) {
            customer.openAccount(account);
        }
        return customer;
    }
}
