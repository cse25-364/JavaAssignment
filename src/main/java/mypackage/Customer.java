package mypackage;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** A bank customer. Holds one or more accounts and the login credentials. */
public class Customer {
    private final String customerId;
    private final String firstName;
    private final String surname;
    private final String address;
    private final String phone;
    private final String username;
    private final String passwordHash; // "salt:hash", never the plain password
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String customerId, String firstName, String surname, String address,
                    String phone, String username, String password) {
        this(customerId, firstName, surname, address, phone, username, validateAndHash(password), true);
    }

    /** Shared constructor. The password is already hashed here (the boolean only tells the two constructors apart). */
    private Customer(String customerId, String firstName, String surname, String address,
                     String phone, String username, String passwordHash, boolean alreadyHashed) {
        require(customerId, "customer ID");
        require(firstName, "first name");
        require(surname, "surname");
        require(address, "address");
        require(phone, "contact number");
        require(username, "username");
        this.customerId = customerId.trim();
        this.firstName = firstName.trim();
        this.surname = surname.trim();
        this.address = address.trim();
        this.phone = phone.trim();
        this.username = username.trim();
        this.passwordHash = passwordHash;
    }

    /** Used by CustomerDAO when loading a stored customer: the password is already stored as a hash. */
    static Customer restore(String customerId, String firstName, String surname, String address,
                            String phone, String username, String passwordHash) {
        return new Customer(customerId, firstName, surname, address, phone, username, passwordHash, true);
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

    public List<Account> getAccounts() { 
        return Collections.unmodifiableList(accounts); 
    }
    public String getCustomerId() { 
        return customerId; 
    }
    public String getFirstName() { 
        return firstName; 
    }
    public String getSurname() { 
        return surname; 
    }
    public String getAddress() { 
        return address;
    }
    public String getPhone() { 
        return phone; 
    }
    public String getUsername() { 
        return username;
    }
    public String getPasswordHash() { 
        return passwordHash; 
    }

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
            //forces to handle the possibility that the requested algorithm name doesn't exist
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
