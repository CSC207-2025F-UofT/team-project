package uses.signup;

import entity.User;

/** What the sign-up use case needs from storage. */
public interface SignupDataAccessInterface {
    boolean existsByName(String username);
    void save(User user);
}
