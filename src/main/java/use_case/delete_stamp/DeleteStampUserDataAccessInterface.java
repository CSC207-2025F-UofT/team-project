package use_case.delete_stamp;

import entities.User;

/**
 * What the Delete Stamp use case needs from user storage: finding a user by username.
 */
public interface DeleteStampUserDataAccessInterface {

    /**
     * Looks up an account by username.
     *
     * @param username the username to look up
     * @return the user, or null if there's no such user
     */
    User get(String username);
}
