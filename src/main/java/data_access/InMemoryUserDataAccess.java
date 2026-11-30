package data_access;

import entity.StudentTaskUser;
import use_case.sign_up.SignUpUserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** An in-memory user store for testing and connecting the Sign Up use case. */
public class InMemoryUserDataAccess implements SignUpUserDataAccessInterface {
    private final Map<String, StudentTaskUser> usersByUsername = new HashMap<>();
    private int nextUniqueId = 1;

    @Override
    public synchronized boolean existsByUsername(String username) {
        return usersByUsername.containsKey(username);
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

    /** Retrieves an account by username for tests and future Login integration. */
    public synchronized Optional<StudentTaskUser> findByUsername(String username) {
        return Optional.ofNullable(usersByUsername.get(username));
    }

    /** Returns the next user ID recorded by the most recent successful save. */
    public synchronized int getNextUniqueId() {
        return nextUniqueId;
    }
}
