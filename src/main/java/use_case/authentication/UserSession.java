package use_case.authentication;

import entity.User;

/**
 * Manages the currently logged-in user.
 */
public interface UserSession {

    /**
     * Returns the current user, or null when logged out.
     *
     * @return the currently logged-in user
     */
    User getCurrentUser();

    /**
     * Starts a session for the given user.
     *
     * @param user the user who successfully logged in
     */
    void setCurrentUser(User user);

    /**
     * Ends the current session.
     */
    void clear();
}