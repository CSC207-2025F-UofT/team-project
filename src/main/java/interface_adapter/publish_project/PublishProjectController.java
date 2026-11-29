package interface_adapter.publish_project;

import use_case.publish_project.PublishProjectInputBoundary;
import use_case.publish_project.PublishProjectInputData;

/**
 * The controller for the Publish Project Use Case.
 */
public class PublishProjectController {
    private final PublishProjectInputBoundary publishProjectInputBoundary;

    public PublishProjectController(PublishProjectInputBoundary publishProjectInputBoundary) {
        this.publishProjectInputBoundary = publishProjectInputBoundary;
    }

    /**
     * Executes the Login Use Case.
     * @param projectId the project id of the publishing project
     * @param name the password of the publishing project
     * @param description the description of the publishing project
     * @param userId the id of the user publishing the project
     * @param displayName the name of the user publishing the project
     */
    public void execute(String projectId, String name, String description, String userId, String displayName) {
        PublishProjectInputData inputData = new PublishProjectInputData(projectId, name, description, userId, displayName);
        publishProjectInputBoundary.execute(inputData);
    }
}
