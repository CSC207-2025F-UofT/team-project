
package data_access;

import entities.User;
import use_case.Login.LoginUserDataAccessInterface;
import use_case.Logout.LogoutUserDataAccessInterface;
import use_case.Signup.SignupUserDataAccessInterface;

import org.mindrot.jbcrypt.BCrypt;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Stores user account credentials in a local properties file and provides
 * data access operations for the Signup, Login, and Logout Use Cases
 * Passwords are stored as BCrypt hashes
 */
public class UserDataAccessObject implements LoginUserDataAccessInterface, SignupUserDataAccessInterface, LogoutUserDataAccessInterface {

    private final Properties users = new Properties();

    private final Path file = Path.of(
            System.getProperty("user.home"),
            ".flicksy", "users.properties");

    private String currentUsername;

    // Load existing accounts
    /**
     * Initializes local account storage and loads previously saved users, if any
     *
     * @throws RuntimeException if the account storage cannot be initialized or read
     */
    public UserDataAccessObject() {
        try {
            Files.createDirectories(file.getParent());

            if (Files.exists(file)) {
                try (InputStream input = Files.newInputStream(file)) {
                    users.load(input);
                }
            }
        }
        catch (IOException e) {
            throw new RuntimeException("Cannot load users", e);
        }
    }

    /**
     * Checks whether a username is already stored
     *
     * @param username the username to look up
     * @return true if the account exists, otherwise false
     */
    @Override
    public boolean existByName(String username) {
        return users.containsKey(username);
    }

    /**
     * Hashes the new user's password and saves the account to local storage
     *
     * @param user the user account to save
     * @throws IllegalArgumentException if the username already exists
     * @throws RuntimeException if the account cannot be written to storage
     */
    @Override
    public void save(User user) {
        String username = user.getName();

        if (existByName(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        String password = BCrypt.hashpw(
                user.getPassword(), BCrypt.gensalt());

        users.setProperty(username, password);

        try (OutputStream output = Files.newOutputStream(file)) {
            users.store(output, "Flicksy Users");
        }
        catch (IOException e) {
            users.remove(username);
            throw new RuntimeException("Cannot save user", e);
        }
    }
    /**
     * Retrieves a stored user with the requested username
     * The returned user's password value is the stored BCrypt hash
     *
     * @param username the username of the account to retrieve
     * @return the stored user, or null if no such account exists
     */
    @Override
    public User get(String username) {
        String passwordHash = users.getProperty(username);

        if (passwordHash == null) {
            return null;
        }

        return new User(username, passwordHash);
    }
    /**
     * Checks a supplied password against the stored BCrypt hash
     *
     * @param username the username to authenticate
     * @param password the password supplied by the user
     * @return true if the account exists and the password matches, otherwise false
     */
    @Override
    public boolean checkPassword(String username, String password) {
        String savedPassword = users.getProperty(username);

        return savedPassword != null
                && BCrypt.checkpw(password, savedPassword);
    }
    /**
     * Sets the username associated with the current login session
     *
     * @param username the current username, or null to clear the session
     */
    @Override
    public void setCurrentUsername(String username) {
        currentUsername = username;
    }
    /**
     * Returns the username associated with the current login session
     *
     * @return the current username, or null if no username is set
     */
    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
    /**
     * Returns the username associated with the current login session
     *
     * @return the current username, or null if no username is set
     */
    @Override
    public String getUsername() {
        return currentUsername;
    }
}
