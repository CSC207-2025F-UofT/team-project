package data_access;

import entities.User;
import java.util.HashMap;
import java.util.Map;
import use_case.change_password.ChangePasswordUserDataAccessInterface;
import use_case.change_username.ChangeUsernameUserDataAccessInterface;
import use_case.delete_account.DeleteAccountUserDataAccessInterface;
import use_case.export_stats.ExportStatsUserDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.open_discover_dishes.OpenDiscoverDishesUserDataAccessInterface;
import use_case.open_profile.OpenProfileUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: uses entities.User (getUserName instead of getName);
 * implements the Change Password, Change Username, Delete Account, Open Profile and Export Stats
 * interfaces.
 */

/**
 * In-memory implementation of the DAO for storing user data. This implementation does NOT persist
 * data between runs of the program.
 */
public class InMemoryUserDataAccessObject
        implements SignupUserDataAccessInterface,
                LoginUserDataAccessInterface,
                LogoutUserDataAccessInterface,
                OpenDiscoverDishesUserDataAccessInterface,
                ChangePasswordUserDataAccessInterface,
                ChangeUsernameUserDataAccessInterface,
                DeleteAccountUserDataAccessInterface,
                OpenProfileUserDataAccessInterface,
                ExportStatsUserDataAccessInterface {

    private final Map<String, User> users = new HashMap<>();

    private String currentUsername;

    @Override
    public boolean existsByName(String identifier) {
        return users.containsKey(identifier);
    }

    @Override
    public void save(User user) {
        users.put(user.getUserName(), user);
    }

    @Override
    public void delete(String username) {
        users.remove(username);
    }

    @Override
    public void updateUsername(String oldUsername, User user) {
        users.remove(oldUsername);
        users.put(user.getUserName(), user);
    }

    @Override
    public User get(String username) {
        return users.get(username);
    }

    @Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}
