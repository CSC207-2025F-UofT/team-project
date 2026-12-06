package use_case.move_stroke;

import entity.Project;

/**
 * DAO interface for the Move Stroke Use Case.
 */
public interface MoveStrokeDataAccessInterface {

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
