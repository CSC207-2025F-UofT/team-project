package dataAccess;

import entity.User;
import uses.signup.SignupDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the DAO for storing user data. This implementation does
 * NOT persist data between runs of the program.
 */
public class InMemoryDataAccessObject implements SignupDataAccessInterface {

    private final Map<String, User> users = new HashMap<>();

    private String currentUsername;

    @Override
    public boolean existsByName(String identifier) {
        return users.containsKey(identifier);
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
    }

    //@Override
    public User get(String username) {
        return users.get(username);
    }

    //@Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    //@Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    //@Override
    public void changePassword(User user) {
        // Replace the old entry with the new password
        users.put(user.getUsername(), user);
    }

}