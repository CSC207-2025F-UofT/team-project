package uses.login;

import entity.User;

import java.util.Optional;

public interface LoginDataAccessInterface {
    boolean existsByName(String username);

    Optional<User> findByUsername(String username);

    boolean verifyPassword(String username, String password);
}

