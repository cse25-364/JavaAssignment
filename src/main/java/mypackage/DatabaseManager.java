package mypackage;

import java.sql.*;

/**
 * Opens connections to the H2 database and creates the tables the first time the program runs.
 * The database is stored in a file (data/bankdb.mv.db) in the project folder, so the data survives restarts.
 */
public final class DatabaseManager {
    // AUTO_SERVER lets you look at the data with the H2 console while the application is running.
    private static final String DEFAULT_URL = "jdbc:h2:./data/bankdb;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private DatabaseManager() {
    }

    /**
     * Opens a connection. The URL can be replaced with the "bank.db.url" system property, which the DAO check
     * uses to work on a throw-away in-memory database so that your real data is never touched.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(System.getProperty("bank.db.url", DEFAULT_URL), USER, PASSWORD);
    }

    /** Creates the three tables if they do not exist yet. Keep this in step with database/schema.sql. */
    public static void createTables() {
        String customers = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id   VARCHAR(20)  PRIMARY KEY,
                    first_name    VARCHAR(60)  NOT NULL,
                    surname       VARCHAR(60)  NOT NULL,
                    street        VARCHAR(100) NOT NULL,
                    plot_number   INT          NOT NULL,
                    po_box        VARCHAR(30),
                    town          VARCHAR(60)  NOT NULL,
                    username      VARCHAR(40)  NOT NULL UNIQUE,
                    password_hash VARCHAR(200) NOT NULL
                )""";
        String accounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number       VARCHAR(20)   PRIMARY KEY,
                    account_type         VARCHAR(20)   NOT NULL,
                    branch               VARCHAR(80)   NOT NULL,
                    customer_id          VARCHAR(20)   NOT NULL,
                    balance              DECIMAL(15,2) NOT NULL DEFAULT 0,
                    employer_name        VARCHAR(100),
                    employer_street      VARCHAR(100),
                    employer_plot_number INT,
                    employer_po_box      VARCHAR(30),
                    employer_town        VARCHAR(60),
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
                )""";
        String transactions = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                    account_number VARCHAR(20)   NOT NULL,
                    txn_type       VARCHAR(30)   NOT NULL,
                    amount         DECIMAL(15,2) NOT NULL,
                    txn_date       TIMESTAMP     NOT NULL,
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
                )""";
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(customers);
            statement.execute(accounts);
            statement.execute(transactions);
        } catch (SQLException e) {
            throw new DatabaseException("Could not create the database tables: " + e.getMessage(), e);
        }
    }
}
