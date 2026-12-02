package use_case.login;

import entity.User;

public interface LoginDataAccessInterface {
    boolean existsByName(String username);

    void save(User user);

    User get(String username);

    void remove(String username);

}
