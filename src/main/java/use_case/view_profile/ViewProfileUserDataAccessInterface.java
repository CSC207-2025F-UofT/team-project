package use_case.view_profile;

import entities.User;

/**
 * The user data access method the View Profile use case needs.
 */
public interface ViewProfileUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);
}