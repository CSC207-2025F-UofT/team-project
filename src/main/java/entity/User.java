package entity;

/**
 * A simple entity representing a user. Users have a username and password..
 */
public class User {
    private String username;
    private String password;

    /**
     * Creates a new user with the given non-empty name and non-empty password.
     * @param username the username
     * @param password the password
     * @throws IllegalArgumentException if the password or name are empty
     */
    public User(String username, String password) {
        if (username.isBlank()){
            throw new IllegalArgumentException("Username cannot be null");
        }
        if (password.isBlank()){
            throw new IllegalArgumentException("Password cannot be null");
        }
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
