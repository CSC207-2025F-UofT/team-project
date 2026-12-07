package use_case.signup;

import entity.User;

/**
 * What the sign-up use case needs from storage.
 * The use case only knows this interface, not whether users live
 * in a HashMap, MongoDB, or anywhere else.
 */
public interface SignupUserDataAccessInterface {

    boolean existsByUsername(String username);

    void save(User user);
}
