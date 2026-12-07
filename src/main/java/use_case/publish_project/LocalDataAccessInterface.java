package use_case.publish_project;

import entity.Project;

import java.io.IOException;

/**
 * DAO interface getting project from local data for the Publish Project Use Case.
 */
public interface LocalDataAccessInterface {

    /**
     * Convert the saved data into project and return it.
     * @param projectId the project id of the project for publishing
     * @return project of the matching id saved in the local data
     */
    Project findProject(String projectId);

    /**
     * Writes project onto file
     * @param project the project to save
     * @throws IOException exception
     */
    void writeProject(Project project) throws IOException;

    /**
     * Marks the project that has been saved so that it does not save multiple times
     * @param projectId the project id saved
     */
    void markSaved(String projectId);
}
