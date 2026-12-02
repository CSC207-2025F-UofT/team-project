package use_case.browse_community;

/**
 * The input data for Browse Community Use Case
 */
public abstract class BrowseCommunityInputData {
    private final String projectId;

    public BrowseCommunityInputData(String projectId) {
        this.projectId = projectId;
    }


    public String getProjectId() {
        return projectId;
    }
}
