package mypackage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** Data access object for accounts and their transactions. All the JDBC code for accounts is in this class. */
public class AccountDAO {

    /**
     * Create or update: saves the account row and adds any transactions that are not in the database yet.
     * Both steps happen in one database transaction, so either everything is saved or nothing is.
     */
    public void save(Account account) {
        String upsert = "MERGE INTO accounts (account_number, account_type, branch, customer_id, balance, "
                + "employer_name, employer_street, employer_plot_number, employer_po_box, employer_town) "
                + "KEY (account_number) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(upsert)) {
                    ps.setString(1, account.getAccountNumber());
                    ps.setString(2, account.getAccountType());
                    ps.setString(3, account.getBranch());
                    ps.setString(4, account.getOwner().getCustomerId());
                    ps.setBigDecimal(5, BigDecimal.valueOf(account.getBalance()));
                    if (account instanceof ChequeAccount cheque) {
                        Address employerAddress = cheque.getEmployerAddress();
                        ps.setString(6, cheque.getEmployerName());
                        ps.setString(7, employerAddress.getStreet());
                        ps.setInt(8, employerAddress.getPlotNumber());
                        ps.setString(9, employerAddress.getPOBox());
                        ps.setString(10, employerAddress.getTown());
                    } else {
                        ps.setNull(6, Types.VARCHAR);
                        ps.setNull(7, Types.VARCHAR);
                        ps.setNull(8, Types.INTEGER);
                        ps.setNull(9, Types.VARCHAR);
                        ps.setNull(10, Types.VARCHAR);
                    }
                    ps.executeUpdate();
                }
                insertNewTransactions(connection, account);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save account " + account.getAccountNumber()
                    + ": " + e.getMessage(), e);
        }
    }

    /** Read: loads all the accounts of one customer, with their balances and transaction history. */
    public List<Account> findByCustomer(Customer owner) {
        String sql = "SELECT account_number, account_type, branch, balance, employer_name, employer_street, "
                + "employer_plot_number, employer_po_box, employer_town "
                + "FROM accounts WHERE customer_id = ? ORDER BY account_number";
        List<Account> accounts = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String number = rs.getString("account_number");
                    String branch = rs.getString("branch");
                    Account account = switch (rs.getString("account_type")) {
                        case "Savings" -> new SavingsAccount(number, branch, owner);
                        case "Investment" -> new InvestmentAccount(number, branch, owner);
                        case "Cheque" -> new ChequeAccount(number, branch, owner, rs.getString("employer_name"),
                                new Address(rs.getString("employer_street"), rs.getInt("employer_plot_number"),
                                        rs.getString("employer_po_box"), rs.getString("employer_town")));
                        default -> throw new DatabaseException("Unknown account type for account " + number, null);
                    };
                    account.restore(rs.getBigDecimal("balance").doubleValue(),
                            loadTransactions(connection, number));
                    accounts.add(account);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not load the accounts: " + e.getMessage(), e);
        }
        return accounts;
    }

    /** Delete: removes an account and (through ON DELETE CASCADE) its transactions. */
    public void delete(String accountNumber) {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete account " + accountNumber + ": " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- helpers

    /** The history of an account only ever grows, so we insert the entries beyond those already stored. */
    private void insertNewTransactions(Connection connection, Account account) throws SQLException {
        int stored = 0;
        try (PreparedStatement count = connection.prepareStatement(
                "SELECT COUNT(*) FROM transactions WHERE account_number = ?")) {
            count.setString(1, account.getAccountNumber());
            try (ResultSet rs = count.executeQuery()) {
                if (rs.next()) {
                    stored = rs.getInt(1);
                }
            }
        }
        List<Transaction> history = account.getTransactions();
        String insert = "INSERT INTO transactions (account_number, txn_type, amount, txn_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(insert)) {
            for (int i = stored; i < history.size(); i++) {
                Transaction t = history.get(i);
                ps.setString(1, account.getAccountNumber());
                ps.setString(2, t.getType());
                ps.setBigDecimal(3, BigDecimal.valueOf(t.getAmount()));
                ps.setTimestamp(4, Timestamp.valueOf(t.getDate()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<Transaction> loadTransactions(Connection connection, String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT txn_type, amount, txn_date FROM transactions WHERE account_number = ? ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getString("txn_type"), rs.getBigDecimal("amount").doubleValue(),
                            rs.getTimestamp("txn_date").toLocalDateTime()));
                }
            }
        }
        return list;
    }
}
