package use_case.login;

import entity.User;

/**
 * Provides access to registered users for login.
 */
public interface LoginUserDataAccessInterface {

    /**
     * Finds a user by email.
     *
     * @param email the user's email address
     * @return the matching user, or null if no user exists
     */
    User findByEmail(String email);
}