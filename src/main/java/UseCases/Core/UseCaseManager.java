package UseCases.Core;

import Entities.Organization;
import Entities.User;

/**
 * The core use case manager singleton responsible for tracking critical variables
 * <p>Access singleton via {@code UseCaseManager.getInstance()}</p>
 */
public class UseCaseManager {
    private static UseCaseManager instance;
    private User currentUser;
    private Organization currentOrg;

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
}
