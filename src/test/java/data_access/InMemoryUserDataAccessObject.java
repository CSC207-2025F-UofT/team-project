package data_access;

import entity.UserProfile;
import use_case.signup.SignUpDataAccessInterface;
import use_case.login.LoginDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

public class InMemoryUserDataAccessObject implements SignUpDataAccessInterface,
        LoginDataAccessInterface{
    //Fake DataAccessObject
    private final Map<String, UserProfile> users =
            new HashMap<>();

    @Override
    public int nextUserId() {
        return users.size() + 1;
    }

    @Override
    public boolean existUserName(String name) {
        return users.containsKey(name);
    }

    @Override
    public void saveUserProfile(UserProfile user) {
        users.put(user.getName(), user);
    }

    @Override
    public UserProfile findUserByUsername(String username) {
        return users.get(username);
    }

    @Override
    public boolean passwordMatches(
            UserProfile user, String password) {

        return user.getPasswordHash().equals("hashed:" + password);
    }
}
