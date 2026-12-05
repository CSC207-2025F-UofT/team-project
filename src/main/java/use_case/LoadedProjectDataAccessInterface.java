package use_case;

import entity.Project;

public interface LoadedProjectDataAccessInterface {

    /**
     * finds the project in the database using the given id
     * @param projectId the id of the project to search for
     * @return project
     */
    Project getProject(String projectId);

    /**
     * Sets the project that is currently open.
     * @param project the project to open
     */
    void setCurrentProject(Project project);

    /**
     * returns the current project
     * @return current project
     */
    Project getCurrentProject();

    /**
     * check if the database holds the project
     * @param projectId id of the project to search for
     * @return true or false
     */
    boolean containsProject(String projectId);

    /**
     * saves the given project in the database
     * @param project project to save
     */
    void saveProject(Project project);

    /**
     * removes the project from memory
     * @param projectId id of the project to unload
     */
    void unloadProject(String projectId);
}
