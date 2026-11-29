package use_case.publish_project;

/**
 * The Input Data for the Publish Project Use Case.
 */
public class PublishProjectInputData {
    private final String projectId;
    private final String name;
    private final String description;
    private final String userId;
    private final String displayName;

    public PublishProjectInputData(String projectId, String name, String description, String userid, String displayName) {
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.userId = userid;
        this.displayName = displayName;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }
}
