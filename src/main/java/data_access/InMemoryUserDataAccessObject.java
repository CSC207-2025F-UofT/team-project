package data_access;

import entity.Cuber;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class InMemoryUserDataAccessObject implements LoginUserDataAccessInterface, SignupUserDataAccessInterface,
        LogoutUserDataAccessInterface {
    private final Map<String, Cuber> cubers = new HashMap<>();
    private String currentUsername;

    // Usernames are case-insensitive: "CubeFan" and "cubefan" are the same account.
    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean existsByName(String username) {
        return cubers.containsKey(normalize(username));
    }

    @Override
    public Cuber get(String username) {
        return cubers.get(normalize(username));
    }

    @Override
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public void save(Cuber cuber) {
        cubers.put(normalize(cuber.getName()), cuber);
    }
}