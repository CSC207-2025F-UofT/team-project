package data_access;

import entity.Project;
import use_case.InMemoryProjectDataAccessInterface;
import use_case.free_draw.FreeDrawDataAccessInterface;
import use_case.save_palette.SavePaletteDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the DAO for storing projects.
 * The open project (its drawings and colour palette) is stored here until Save Project writes it to a file.
 */
public class InMemoryProjectDataAccessObject implements FreeDrawDataAccessInterface,
        SavePaletteDataAccessInterface, InMemoryProjectDataAccessInterface {

    private final Map<String, Project> projects = new HashMap<>();

    private Project currentProject;

    /**
     * Sets the project that is currently open.
     * @param project the project to open
     */
    public void setCurrentProject(Project project) {
        this.currentProject = project;
        if (project != null) {
            projects.put(project.getId(), project);
        }
    }

    @Override
    public Project getCurrentProject() {
        return currentProject;
    }

    @Override
    public void save(Project project) {
        projects.put(project.getId(), project);
    }
}
