package mypackage;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** A bank customer. Holds one or more accounts and the login credentials. */
public class Customer {
    private final String customerID;
    private final String firstname;
    private final String surname;
    private final Address address;
    private final String username;
    private final String passwordHash; // "salt:hash", never the plain password
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String customerID, String firstname, String surname, Address address,
                    String username, String password) {
        this(customerID, firstname, surname, address, username, validateAndHash(password), true);
    }

    /** Shared constructor. The password is already hashed here (the boolean only tells the two constructors apart). */
    private Customer(String customerID, String firstname, String surname, Address address,
                     String username, String passwordHash, boolean alreadyHashed) {
        require(customerID, "customer ID");
        require(firstname, "first name");
        require(surname, "surname");
        if (address == null) {
            throw new IllegalArgumentException("Please enter the address.");
        }
        require(username, "username");
        this.customerID = customerID.trim();
        this.firstname = firstname.trim();
        this.surname = surname.trim();
        this.address = address;
        this.username = username.trim();
        this.passwordHash = passwordHash;
    }

    /** Used by CustomerDAO when loading a stored customer: the password is already stored as a hash. */
    static Customer restore(String customerID, String firstname, String surname, Address address,
                            String username, String passwordHash) {
        return new Customer(customerID, firstname, surname, address, username, passwordHash, true);
    }

    /** Adds an account that this customer owns. */
    public void openAccount(Account account) {
        if (account == null || account.getOwner() != this) {
            throw new IllegalArgumentException("The account does not belong to this customer.");
        }
        if (!accounts.contains(account)) {
            accounts.add(account);
        }
    }

    public boolean verifyPassword(String password) {
        if (password == null) {
            return false;
        }
        String[] parts = passwordHash.split(":");
        return hash(parts[0], password).equals(parts[1]);
    }

    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }
    public String getCustomerId() { return customerID; }
    public String getFirstName() { return firstname; }
    public String getSurname() { return surname; }
    public Address getAddress() { return address; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Please enter the " + field + ".");
        }
    }

    private static String validateAndHash(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password must have at least 6 characters.");
        }
        return hashWithNewSalt(password);
    }

    private static String hashWithNewSalt(String password) {
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        return salt + ":" + hash(salt, password);
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
