
package use_case.Login;

import entities.User;

/**
 * Defines account and session operations for the Login Use Case.
 */
public interface LoginUserDataAccessInterface {

    /**
     * Checks whether an account with the given username exists.
     *
     * @param username username to check
     * @return true if the username is already registered, false otherwise
     */
    boolean existByName(String username);

    /**
     * Stores the provided user account.
     *
     * @param user the user entity to save
     */
    void save(User user);

    /**
     * Looks up a user account by username.
     *
     * @param username the username to look up
     * @return the matching user, or null if no account exists
     */
    User get(String username);

    /**
     * Checks whether the supplied password matches the stored password hash.
     *
     * @param username the username whose password is being checked
     * @param password the password given by the user
     * @return true if the password matches the stored hash, false otherwise
     */
    boolean checkPassword(String username, String password);

    /**
     * Sets the current username for the active session.
     *
     * @param name the username to store for the session
     */
    void setCurrentUsername(String name);

    /**
     * Returns the username for the current session.
     *
     * @return the current username, or null if no user is logged in
     */
    String getCurrentUsername();
}
