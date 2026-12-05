package entities;

import java.util.UUID;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: generates a UUID user ID at sign up; added create(userId, userName, password) for
 * loading saved users.
 */

/** Creates users. */
public class UserFactory {

    /**
     * Creates a new user with a freshly generated user ID.
     *
     * @param userName the username
     * @param password the password
     * @return the new user
     */
    public User create(String userName, String password) {
        String userId = UUID.randomUUID().toString();
        return new User(userId, userName, password);
    }

    /**
     * Creates a user with an existing user ID, e.g. when loading saved users.
     *
     * @param userId the user's ID
     * @param userName the username
     * @param password the password
     * @return the user
     */
    public User create(String userId, String userName, String password) {
        return new User(userId, userName, password);
    }
}
