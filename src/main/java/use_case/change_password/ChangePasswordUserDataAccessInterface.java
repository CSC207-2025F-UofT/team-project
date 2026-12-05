package use_case.change_password;

import entities.User;

/**
 * The data access methods the Change Password use case needs.
 */
public interface ChangePasswordUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);

    /**
     * Saves the user, replacing any saved user with the same username.
     *
     * @param user the user to save
     */
    void save(User user);
}