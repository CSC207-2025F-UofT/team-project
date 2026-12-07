package use_case.signup;

import entity.User;

/**
 * Data Access Interface to be implemented by Data Access
 * following CA protocols!
 */
public interface SignupDataAccessInterface {
    // If username exsists already in Database, need another unique username
    boolean usernameExists(String username);

    // If email exists already in Database, need another UofT email
    boolean emailExists(String email);

    void save(User user);
}
