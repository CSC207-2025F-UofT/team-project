
package use_case.Signup;

import entities.User;

/**
 * Defines account lookup and persistence operations required for signup.
 */
public interface SignupUserDataAccessInterface {

    /**
     * Checks whether an account with the supplied username already exists.
     *
     * @param username the username to check
     * @return true if the username is already registered, otherwise false
     */
    boolean existByName(String username);

    /**
     * Saves a newly created user account.
     *
     * @param user the user account to save
     */
    void save(User user);
}
