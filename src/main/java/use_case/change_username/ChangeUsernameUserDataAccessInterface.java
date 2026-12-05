package use_case.change_username;

import entities.User;

/**
 * The data access methods the Change Username use case needs.
 */
public interface ChangeUsernameUserDataAccessInterface {

    /**
     * Checks if the given username exists.
     *
     * @param username the username to look for
     * @return true if a user with the given username exists; false otherwise
     */
    boolean existsByName(String username);

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);

    /**
     * Saves a user whose username has changed, removing them under the old username.
     *
     * @param oldUsername the username the user had before
     * @param user the user, already holding the new username
     */
    void updateUsername(String oldUsername, User user);

    /**
     * Sets the username of the logged-in user.
     *
     * @param username the new username of the logged-in user
     */
    void setCurrentUsername(String username);
}