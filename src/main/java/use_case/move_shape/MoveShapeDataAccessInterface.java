package use_case.move_shape;

import entity.Project;

/**
 * DAO interface for the Move Shape Use Case.
 */
public interface MoveShapeDataAccessInterface {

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
