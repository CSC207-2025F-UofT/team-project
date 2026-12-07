package use_case.publish_project;

import entity.Project;
import entity.User;
import use_case.authentication.UserSession;

/**
 * The Publishing Project Interactor.
 */
public class PublishProjectInteractor implements PublishProjectInputBoundary {
    private final LocalDataAccessInterface localDataAccessObject;
    private final PublishProjectDataAccessInterface communityDataAccessObject;
    private final PublishProjectOutputBoundary publishProjectPresenter;
    private final UserSession userSession;

    public PublishProjectInteractor(LocalDataAccessInterface localDataAccessInterface,
                                    PublishProjectDataAccessInterface publishProjectDataAccessInterface,
                                    PublishProjectOutputBoundary publishProjectOutputBoundary, UserSession userSession) {
        this.localDataAccessObject = localDataAccessInterface;
        this.communityDataAccessObject = publishProjectDataAccessInterface;
        this.publishProjectPresenter = publishProjectOutputBoundary;
        this.userSession = userSession;
    }

    @Override
    public void execute(PublishProjectInputData inputData) {
        User user = userSession.getCurrentUser();
        if (user == null) {
            publishProjectPresenter.prepareFailView("Not logged in.");
        } else if (inputData.getProjectId() == null || inputData.getProjectId().isBlank()) {
            publishProjectPresenter.prepareFailView("No project exists.");
        } else if (inputData.getName() == null || inputData.getName().isBlank()) {
            publishProjectPresenter.prepareFailView("Name cannot be empty.");
        } else if (inputData.getDescription() == null || inputData.getDescription().isBlank()) {
            publishProjectPresenter.prepareFailView("Description cannot be empty.");
        } else {
            Project project = getProject(inputData.getProjectId());

            if (project == null) {
                publishProjectPresenter.prepareFailView("No projects has been found.");
            } else {
                if (project.getIsPublished()) {
                    republishProject(project, inputData.getProjectId(), inputData.getName(),
                            inputData.getDescription(), user.getUserId(), user.getDisplayName());
                }
                else {
                    publishProject(project, inputData.getProjectId(), inputData.getName(),
                            inputData.getDescription(), user.getUserId(), user.getDisplayName());
                }

                final PublishProjectOutputData outputData = new PublishProjectOutputData(project.getName());
                publishProjectPresenter.prepareSuccessView(outputData);
            }
        }
    }

    private Project getProject(String projectId) {
        return localDataAccessObject.findProject(projectId);
    }

    private void publishProject(Project project, String projectId, String name, String description, String userId, String displayName) {
        project.updateIsPublished();
        communityDataAccessObject.addToCommunity(project, projectId, name, description, userId, displayName);
    }

    private void republishProject(Project project, String projectId, String name, String description, String userId, String displayName) {
        communityDataAccessObject.modifyInCommunity(project, projectId, name, description, userId, displayName);
    }
}
