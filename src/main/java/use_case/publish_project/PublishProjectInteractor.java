package use_case.publish_project;

import entity.Project;
import use_case.CommunityDataAccessInterface;

/**
 * The Publishing Project Interactor.
 */
public class PublishProjectInteractor implements PublishProjectInputBoundary {
    private final LocalDataAccessInterface localDataAccessObject;
    private final CommunityDataAccessInterface communityDataAccessObject;
    private final PublishProjectOutputBoundary publishProjectPresenter;

    public PublishProjectInteractor(LocalDataAccessInterface localDataAccessInterface,
                                    CommunityDataAccessInterface communityDataAccessInterface,
                                    PublishProjectOutputBoundary publishProjectOutputBoundary) {
        this.localDataAccessObject = localDataAccessInterface;
        this.communityDataAccessObject = communityDataAccessInterface;
        this.publishProjectPresenter = publishProjectOutputBoundary;
    }

    @Override
    public void execute(PublishProjectInputData inputData) {
        if (inputData.getUserId().isEmpty()) {
            publishProjectPresenter.prepareFailView("Not logged in.");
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
                    republishProject(project, inputData.getProjectId(), inputData.getName(), inputData.getDescription(), inputData.getUserId(), inputData.getDisplayName());
                }
                else {
                    publishProject(project, inputData.getProjectId(), inputData.getName(), inputData.getDescription(), inputData.getUserId(), inputData.getDisplayName());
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
