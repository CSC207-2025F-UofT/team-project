package use_case.delete_account;

import entities.User;

/**
 * The user data access methods the Delete Account use case needs.
 */
public interface DeleteAccountUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);

    /**
     * Deletes the user with the given username.
     *
     * @param username the username of the user to delete
     */
    void delete(String username);

    /**
     * Sets the username of the logged-in user.
     *
     * @param username the username, or null when nobody is logged in
     */
    void setCurrentUsername(String username);
}