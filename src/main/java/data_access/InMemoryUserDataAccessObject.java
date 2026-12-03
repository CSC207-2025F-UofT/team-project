
package data_access;

import entity.User;
import use_case.login.LoginDataAccessInterface;
import use_case.register.RegisterDataAccessInterface;
import java.util.HashMap;
import java.util.Map;

public class InMemoryUserDataAccessObject
        implements LoginDataAccessInterface,
                    RegisterDataAccessInterface {

    private final Map<String, User> users = new HashMap<>();

    @Override
    public User getUser(String username) {
        return users.get(username);
    }

    @Override
    public boolean existsByName(String username) {
        return users.containsKey(username);
    }

    @Override
    public void save(User user) {
        if (existsByName(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists.");
        }

        users.put(user.getUsername(), user);
    }
}

