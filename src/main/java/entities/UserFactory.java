
package entities;

/**
 * Creates User entities from signup information.
 */
public class UserFactory {

    /**
     * Creates a new user with the given username and password.
     *
     * @param username the username associated with the account
     * @param password the password supplied by the user
     * @return the newly constructed user entity
     * @throws IllegalArgumentException if the name or password is empty
     */
    public User create(final String username, final String password) {
        return new User(username, password);
    }
}
