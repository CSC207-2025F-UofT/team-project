package data_access;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import entity.User;
import use_case.login.LoginUserDataAccessInterface;

/**
 * Stores user accounts in memory.
 */
public class InMemoryUserDataAccessObject
        implements LoginUserDataAccessInterface {

    private final Map<String, User> users = new HashMap<>();

    @Override
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }

        return users.get(normalizeEmail(email));
    }

    public void save(User user) {
        Objects.requireNonNull(user, "User cannot be null.");

        String email = normalizeEmail(user.getEmail());

        if (users.containsKey(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        users.put(email, user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}