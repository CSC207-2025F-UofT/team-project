package use_case.open_profile;

import entities.User;

/** The user data access method the Open Profile use case needs. */
public interface OpenProfileUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);
}
