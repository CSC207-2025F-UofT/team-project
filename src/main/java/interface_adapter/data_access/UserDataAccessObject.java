package interface_adapter.data_access;

import entity.User;
import entity.UserFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.data_access.UserDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

public class UserDataAccessObject implements UserDataAccessInterface {

    private static final String USER_PATH = "src/data/users.json";
    private final FileAccessInterface gitHubAPI;
    private GitHubFile userFile;
    private final UserFactory userFactory;
    private final Map<String, User> usernameMap = new HashMap<>();
    private final Map<String, User> emailMap = new HashMap<>();

    public UserDataAccessObject(FileAccessInterface gitHubAPI, UserFactory userFactory) {
        this.gitHubAPI = gitHubAPI;
        this.userFactory = userFactory;
        userFile = gitHubAPI.readFile(USER_PATH);
        loadUsers(userFile.getContent());
    }

    public User retrieveUserByUsernameOrEmail(String usernameOrEmail) {
        return usernameMap.containsKey(usernameOrEmail) ? usernameMap.get(usernameOrEmail) : emailMap.get(usernameOrEmail);
    }

    @Override
    public void saveUser(User user){
        saveToMaps(user.getUsername(), user.getEmail(), user);
        JSONObject newUser = userToJSON(user);
        userFile.addObject(newUser);
        gitHubAPI.writeFile("User " + user.getUserID() + " registered", userFile);
    }

    @Override
    public boolean checkUsernameExist(String username) {
        return usernameMap.containsKey(username);
    }

    @Override
    public boolean checkEmailExist(String email) {
        return emailMap.containsKey(email);
    }

    @Override
    public void changePassword(User user, String passwordHash, String salt) {
        JSONObject userData = getJSONUser(user.getUserID());
        editExistingUser(user, "passwordHash", passwordHash);
        editExistingUser(user, "salt", salt);
        userData.put("passwordHash", passwordHash).put("salt", salt);
        gitHubAPI.writeFile("User " + user.getUserID() + " changed their password", userFile);
    }

    private JSONObject getJSONUser(String userID){
        JSONArray users = userFile.getContent();
        for(int i = 0; i < users.length(); i++){
            if(users.getJSONObject(i).getString("id").equals(userID)){
                return  users.getJSONObject(i);
            }
        }
        return null;
    }

    private void loadUsers(JSONArray content) {
        for(int i=0; i<content.length(); i++) {
            JSONObject userData = content.getJSONObject(i);
            User curUser = JSONToUser(userData);
            saveToMaps(userData.getString("username"), userData.getString("email"), curUser);
        }
    }

    private void saveToMaps(String username, String email, User user){
        usernameMap.put(username, user);
        emailMap.put(email, user);
    }

    private void editExistingUser(User user, String field, String newValue){
        switch(field){
            case "salt":
                user.changeSalt(newValue);
                break;
            case "passwordHash":
                user.changePasswordHash(newValue);
                break;
            case "email":
                emailMap.remove(user.getEmail());
                user.changeEmail(newValue);
                emailMap.put(user.getEmail(), user);
                break;
            case "username":
                usernameMap.remove(user.getUsername());
                user.changeUsername(newValue);
                usernameMap.put(user.getUsername(), user);
                break;
        }
    }

    private JSONObject userToJSON(User user){
        return new JSONObject()
                .put("id", user.getUserID())
                .put("username", user.getUsername())
                .put("passwordHash", user.getPasswordHash())
                .put("email", user.getEmail())
                .put("salt", user.getSalt());
    }

    private User JSONToUser(JSONObject userData){
        return userFactory.create(
                userData.getString("id"),
                userData.getString("username"),
                userData.getString("passwordHash"),
                userData.getString("email"),
                userData.getString("salt"));
    }
}
