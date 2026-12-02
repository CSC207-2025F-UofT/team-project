package entities;
// Credit -- The code for user has been taken from past lab exercise

/**
 * Represents a user account with a username and a stored password value
 */
public class User {

    private final String name;
    private final String password;

    /**
     * Creates a new user with the given non-empty name and non-empty password.
     *
     * @param name the username
     * @param password the password
     * @throws IllegalArgumentException if the password or name are empty
     */
    public User(String name, String password) {
        if ("".equals(name)) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if ("".equals(password)) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        this.name = name;
        this.password = password;
    }

    /**
     * Return the user name
     *
     * @return the username
     */
    public String getName() {
        return name;
    }

    /**
     * Return the stored password value
     *
     * @return the stored password value
     */
    public String getPassword() {
        return password;
    }

}
