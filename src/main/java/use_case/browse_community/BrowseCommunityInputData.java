package use_case.browse_community;

import entity.User;

/**
 * The input data for Browse Community Use Case
 */
public abstract class BrowseCommunityInputData {
    private final User user;
    private final String projectId;

    public BrowseCommunityInputData(User user, String projectId) {
        this.user = user;
        this.projectId = projectId;
    }

    public User getUser() {
        return user;
    }

    public String getProjectId() {
        return projectId;
    }
}
