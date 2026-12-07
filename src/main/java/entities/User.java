package entities;

/**
 * Represents a user account with a username and a stored password value.
 */
public class User {

    /**
     * The username associated with the account.
     */
    private final String name;

    /**
     * The stored password value.
     */
    private final String password;

    /**
     * Creates a new user with the given non-empty name and password.
     *
     * @param username the username
     * @param userPassword the password
     * @throws IllegalArgumentException if the password or name are empty
     */
    public User(final String username, final String userPassword) {
        if ("".equals(username)) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if ("".equals(userPassword)) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        this.name = username;
        this.password = userPassword;
    }

    /**
     * Returns the username.
     *
     * @return the username
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the stored password value.
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }
}
