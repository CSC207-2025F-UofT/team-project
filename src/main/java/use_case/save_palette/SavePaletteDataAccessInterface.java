package use_case.save_palette;

import entity.Project;

/**
 * DAO interface for the Save Colour Palette Use Case.
 */
public interface SavePaletteDataAccessInterface {

    /**
     * Returns the project that is currently open.
     * @return the current project
     */
    Project getCurrentProject();

    /**
     * Saves the project (for now, in memory; later, Save Project writes it to a file).
     * @param project the project to save
     */
    void save(Project project);
}
