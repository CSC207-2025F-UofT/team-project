package data_access;

import entity.StudentTaskUser;
import use_case.sign_up.SignUpUserDataAccessInterface;
import use_case.login.LoginDataAccessInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A shared in-memory user store for Sign Up and Login. */
public class InMemoryUserDataAccess implements SignUpUserDataAccessInterface, LoginDataAccessInterface {
    private final Map<String, StudentTaskUser> usersByUsername = new HashMap<>();
    private int nextUniqueId = 1;

    @Override
    public synchronized boolean existsByUsername(String username) {
        return username != null && usersByUsername.containsKey(username);
    }

    /**
     * Saves an account and its next available ID together. A rejected save
     * leaves both the existing accounts and the stored ID counter unchanged.
     */
    @Override
    public synchronized boolean saveUser(StudentTaskUser user, int nextUniqueId) {
        Objects.requireNonNull(user, "User cannot be null.");
        String username = Objects.requireNonNull(user.getUsername(), "Username cannot be null.");
        int userId = user.getUniqueUserId();

        if (existsByUsername(username) || userId <= 0
                || nextUniqueId <= userId || nextUniqueId < this.nextUniqueId) {
            return false;
        }

        // User IDs must also be unique, even when usernames differ.
        for (StudentTaskUser existingUser : usersByUsername.values()) {
            if (existingUser.getUniqueUserId() == userId) {
                return false;
            }
        }

        usersByUsername.put(username, user);
        this.nextUniqueId = nextUniqueId;
        return true;
    }

    /**
     * Adds a pre-existing account for Login or loading test data, preserving uniqueness
     * and advancing the stored ID counter if necessary. Seed users before constructing
     * the shared StudentUserFactory from getNextUniqueId().
     */
    public synchronized void addUser(StudentTaskUser user) {
        if (user == null || user.getUsername() == null) {
            throw new IllegalArgumentException("User and username cannot be null.");
        }
        int userId = user.getUniqueUserId();
        if (userId <= 0 || userId == Integer.MAX_VALUE
                || !saveUser(user, Math.max(nextUniqueId, userId + 1))) {
            throw new IllegalArgumentException("User could not be added.");
        }
    }

    @Override
    public synchronized StudentTaskUser getByUsername(String username) {
        return username == null ? null : usersByUsername.get(username);
    }

    /** Retrieves an account by username for tests. */
    public synchronized Optional<StudentTaskUser> findByUsername(String username) {
        return Optional.ofNullable(getByUsername(username));
    }

    /** Returns the next user ID recorded by the most recent successful save. */
    public synchronized int getNextUniqueId() {
        return nextUniqueId;
    }
}
