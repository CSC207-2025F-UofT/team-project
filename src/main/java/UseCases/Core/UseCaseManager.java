package UseCases.Core;

import Entities.Organization;
import Entities.User;

import java.util.HashMap;

/**
 * The core use case manager singleton responsible for tracking critical variables
 * <p>Access singleton via {@code UseCaseManager.getInstance()}</p>
 */
public class UseCaseManager {
    private static UseCaseManager instance;
    private User currentUser;
    private Organization currentOrg;

    private HashMap<String, UserContainer> userContainers;

    private UseCaseManager() {}

    public static UseCaseManager getInstance() {
        if (instance == null) {
            instance = new UseCaseManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public Organization getCurrentOrg() {
        return currentOrg;
    }

    public void setCurrentOrg(Organization currentOrg) {
        this.currentOrg = currentOrg;
    }

    public HashMap<String, UserContainer> getUserContainers() {
        return userContainers;
    }

    public void setUserContainers(HashMap<String, UserContainer> userContainers) {
        this.userContainers = userContainers;
    }

    public UserContainer getUserContainer(String username) {
        return userContainers.get(username);
    }

    public UserContainer getUserContainer() {
        return getUserContainer(currentUser.getUsername());
    }
}
