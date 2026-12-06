package use_case.login;

import entity.User;

/**
 * DAO interface for the Login Use Case.
 */
public interface LoginUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the matching user, or null when the username is null or unknown
     */
    User get(String username);

    void setCurrentUsername(String name);
}
