package uses.login;

import entity.User;

import java.util.Optional;

/** What the log-in use case needs from storage. */
public interface LoginDataAccessInterface {
    boolean existsByName(String username);

    Optional<User> findByUsername(String username);

    boolean verifyPassword(String username, String password);
}

