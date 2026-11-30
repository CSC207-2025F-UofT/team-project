package use_case.open_add_stamp;

import entities.User;

/**
 * The user data the Open Add Stamp use case needs.
 */
public interface OpenAddStampUserDataAccessInterface {

    /**
     * Returns the username of whoever is logged in.
     *
     * @return the current username, or null if nobody is logged in
     */
    String getCurrentUsername();

    /**
     * Looks up a user by username.
     *
     * @param username the username to look up
     * @return the user, or null if there is no such user
     */
    User get(String username);
}