package use_case;

import entity.Project;

public interface InMemoryProjectDataAccessInterface {
    /**
     * Returns the project that is currently open.
     * @return the current project
     */
    Project getCurrentProject();

    /**
     * Saves the project.
     * @param project the project to save
     */
    void save(Project project);
}

