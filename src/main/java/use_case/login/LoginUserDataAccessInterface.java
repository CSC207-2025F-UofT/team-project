package use_case.login;

import entity.User;

import java.util.Optional;

/** What the log-in use case needs from storage: look a user up by username. */
public interface LoginUserDataAccessInterface {

    Optional<User> findByUsername(String username);
}
