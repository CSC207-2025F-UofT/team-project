package use_case.signup;

import entity.User;

public interface SignupDataAccessInterface {
    boolean usernameExists(String username);

    void save(User user);
}
