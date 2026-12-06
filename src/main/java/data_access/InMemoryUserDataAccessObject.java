package data_access;

import entity.User;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Stores users in memory (a HashMap) instead of a real database.
 * Everything is lost when the app closes, which is fine for development
 * and tests. MongoUserDataAccessObject is the real-database version.
 */
public class InMemoryUserDataAccessObject
        implements SignupUserDataAccessInterface, LoginUserDataAccessInterface {
    private final Map<String, User> users = new HashMap<>();

    @Override
    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    @Override
    public void save(User user) {
        users.put(user.username(), user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }
}
