package data_access;

import entity.StudentTaskUser;
import java.util.HashMap;
import java.util.Map;
import use_case.login.LoginDataAccessInterface;

public class InMemoryUserDataAccess implements LoginDataAccessInterface {
    private final Map<String, StudentTaskUser> usersByUsername = new HashMap<>();

    public void addUser(StudentTaskUser user) {
        if (user == null || user.getUsername() == null) {
            throw new IllegalArgumentException("User and username cannot be null.");
        }
        usersByUsername.put(user.getUsername(), user);
    }

    @Override
    public boolean existsByUsername(String username) {
        return username != null && usersByUsername.containsKey(username);
    }

    @Override
    public StudentTaskUser getByUsername(String username) {
        if (username == null) {
            return null;
        }
        return usersByUsername.get(username);
    }
}