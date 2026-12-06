
package data_access;

import entity.User;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.login.LoginDataAccessInterface;
import use_case.register.RegisterDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Stores registered users in a JSON file.
 */
public class FileUserDataAccessObject
        implements LoginDataAccessInterface,
        RegisterDataAccessInterface {

    private final Path jsonFile;
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserDataAccessObject(Path jsonFile) {
        this.jsonFile = jsonFile;

        if (Files.exists(jsonFile)) {
            load();
        }
    }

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
            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        users.put(user.getUsername(), user);

        try {
            write();
        } catch (UncheckedIOException e) {
            users.remove(user.getUsername());
            throw e;
        }
    }

    private void load() {
        try {
            String content = new String(
                    Files.readAllBytes(jsonFile),
                    StandardCharsets.UTF_8);

            JSONArray array =
                    new JSONObject(content).getJSONArray("users");

            for (int i = 0; i < array.length(); i++) {
                User user = fromJson(array.getJSONObject(i));
                users.put(user.getUsername(), user);
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not read user file " + jsonFile, e);
        }
    }

    private void write() {
        JSONArray array = new JSONArray();

        for (User user : users.values()) {
            array.put(toJson(user));
        }

        JSONObject root = new JSONObject().put("users", array);

        try {
            Path parent = jsonFile.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.write(jsonFile,
                    root.toString(2).getBytes(StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not write user file " + jsonFile, e);
        }
    }

    private static JSONObject toJson(User user) {
        return new JSONObject()
                .put("userId", user.getUserId())
                .put("username", user.getUsername())
                .put("passwordHash", user.getPasswordHash());
    }

    private static User fromJson(JSONObject json) {
        return new User(
                json.getString("userId"),
                json.getString("username"),
                json.getString("passwordHash"));
    }
}
