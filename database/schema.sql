-- Banking System database schema (H2). Keep in step with DatabaseManager.createTables().

CREATE TABLE IF NOT EXISTS customers (
    customer_id   VARCHAR(20)  PRIMARY KEY,
    first_name    VARCHAR(60)  NOT NULL,
    surname       VARCHAR(60)  NOT NULL,
    street        VARCHAR(100) NOT NULL,          -- the customer's Address
    plot_number   INT          NOT NULL,
    po_box        VARCHAR(30),                    -- optional
    town          VARCHAR(60)  NOT NULL,
    username      VARCHAR(40)  NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number       VARCHAR(20)   PRIMARY KEY,
    account_type         VARCHAR(20)   NOT NULL,   -- Savings, Investment or Cheque
    branch               VARCHAR(80)   NOT NULL,
    customer_id          VARCHAR(20)   NOT NULL,
    balance              DECIMAL(15,2) NOT NULL DEFAULT 0,
    employer_name        VARCHAR(100),             -- Cheque accounts only
    employer_street      VARCHAR(100),             -- the employer's Address (Cheque accounts only)
    employer_plot_number INT,
    employer_po_box      VARCHAR(30),
    employer_town        VARCHAR(60),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transactions (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20)   NOT NULL,
    txn_type       VARCHAR(30)   NOT NULL,         -- Deposit, Withdrawal, Interest, Opening deposit
    amount         DECIMAL(15,2) NOT NULL,         -- positive = money in, negative = money out
    txn_date       TIMESTAMP     NOT NULL,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);
