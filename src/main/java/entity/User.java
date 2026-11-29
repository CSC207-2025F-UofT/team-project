package entity;

import java.util.UUID;
/**
 * A simple entity representing a user. Users have a username and password..
 */
public class User {

    private final String id;
    private final String name;
    private final String password;

    /**
     * Creates a new user with the given non-empty name and non-empty password.
     * @param name the username
     * @param password the password
     * @throws IllegalArgumentException if the password or name are empty
     */

    public User(String name, String password) {
        this(UUID.randomUUID().toString(), name, password);
    }

    public User(String id, String name, String password) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }

        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getName() { return name; }

    public String getPassword() { return password; }

    public String getId() { return id; }


}
