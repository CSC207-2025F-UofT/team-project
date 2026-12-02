package use_case.signup;

import entity.User;

/**
 * Provides account storage for registration.
 */
public interface SignupUserDataAccessInterface {

    User findByEmail(String email);

    void save(User user);
}