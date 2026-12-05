package use_case.login;

import entities.User;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: uses entities.User instead of entity.User.
 */

/**
 * DAO interface for the Login Use Case.
 */
public interface LoginUserDataAccessInterface {

    /**
     * Checks if the given username exists.
     *
     * @param username the username to look for
     * @return true if a user with the given username exists; false otherwise
     */
    boolean existsByName(String username);

    /**
     * Saves the user.
     *
     * @param user the user to save
     */
    void save(User user);

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user with the given username
     */
    User get(String username);

    /**
     * Remembers who is logged in.
     *
     * @param name the username of the logged-in user, or null after logging out
     */
    void setCurrentUsername(String name);

    /**
     * Returns who is logged in.
     *
     * @return the logged-in username, or null if nobody is logged in
     */
    String getCurrentUsername();
}