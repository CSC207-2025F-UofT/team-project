package use_case.draw_shape;

import entity.Project;

/**
 * DAO interface for the Draw Shape Use Case.
 */
public interface DrawShapeDataAccessInterface {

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
