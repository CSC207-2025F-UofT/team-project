package data_access;

import entity.Project;
import use_case.draw_shape.DrawShapeDataAccessInterface;
import use_case.InMemoryProjectDataAccessInterface;
import use_case.free_draw.FreeDrawDataAccessInterface;
import use_case.move_shape.MoveShapeDataAccessInterface;
import use_case.move_stroke.MoveStrokeDataAccessInterface;
import use_case.save_palette.SavePaletteDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the DAO for storing projects.
 */
public class InMemoryProjectDataAccessObject implements FreeDrawDataAccessInterface,
        use_case.create_project.CreateProjectDataAccessInterface,
        SavePaletteDataAccessInterface, DrawShapeDataAccessInterface, MoveShapeDataAccessInterface,
        MoveStrokeDataAccessInterface, InMemoryProjectDataAccessInterface {

    private final Map<String, Project> projects = new HashMap<>();

    private Project currentProject;

    /**
     * Sets the project that is currently open.
     * @param project the project to open
     */
    @Override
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
