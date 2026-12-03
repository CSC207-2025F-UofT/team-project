package data_access;

import java.util.Objects;

import entity.User;
import use_case.authentication.UserSession;

/**
 * Stores the current user for this running application.
 */
public class InMemoryUserSession implements UserSession {

    private User currentUser;

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void setCurrentUser(User user) {
        currentUser = Objects.requireNonNull(
                user, "Current user cannot be null.");
    }

    @Override
    public void clear() {
        currentUser = null;
    }
}