package data_access;

import entity.user.User;
import use_case.login.LoginAccessInterface;
import use_case.sign_up.SignUpAccessInterface;
import use_case.profile.ProfileAccessInterface;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import use_case.welcome.WelcomeUserDataAccessInterface;

public class UserDataAccess implements SignUpAccessInterface, LoginAccessInterface, ProfileAccessInterface,
    WelcomeUserDataAccessInterface {
    private static final String DEFAULT_FILE ="data/users.json";
    private final Path jsonFile;
    private final Map<String, User> users = new HashMap<>();


    public UserDataAccess() {
        this(DEFAULT_FILE);
    }

    public UserDataAccess(String jsonPath){
        this.jsonFile = Paths.get(jsonPath);
        load();
    }
    @Override
    public boolean existByUserName(String username){
        return users.containsKey(username);
    }

    @Override
    public User getUser(String username) {
        return users.get(username);
    }

    @Override
    public void save(User user) {
        String username = user.getUsername();
        User previous = users.put(username, user);

        try {
            writeToFile();
        } catch (IllegalStateException e) {
            if(previous == null){
                users.remove(username);
            } else {
                users.put(username, previous);
            }
            throw e;
        }
    }

    private JSONObject toJson(User user) {
        JSONObject json = new JSONObject();

        json.put("id", user.getId());
        json.put("username", user.getUsername());
        json.put("password", user.getPasswordH());
        json.put("name", user.getName());
        json.put("zipCode", user.getZipCode());
        json.put("countryCode", user.getCountryCode());

        return json;

    }

    private User fromJson(JSONObject json){
        return new User(
            json.getString("id"),
            json.getString("username"),
            json.getString("password"),
            json.getString("name"),
            json.getString("zipCode"),
            json.getString("countryCode")
        );
    }

    private void load() {
        if (!Files.exists(jsonFile)) {
            return;
        }

        try {
            String content = Files.readString(jsonFile);
            JSONObject root = new JSONObject(content);

            for (String username : root.keySet()) {
                JSONObject json = root.getJSONObject(username);
                User user = fromJson(json);

                users.put(username, user);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load users", e);
        }
    }

    private void writeToFile() {
        JSONObject root = new JSONObject();

        for (User user: users.values()) {
            root.put(user.getUsername(), toJson(user));
        }

        try {
            if (jsonFile.getParent() != null) {
                Files.createDirectories(jsonFile.getParent());
            }
            Files.writeString(jsonFile, root.toString(2));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save users.", e);
        }
    }

}
