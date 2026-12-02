package data_access;

import entity.Project;
import use_case.create_project.CreateProjectDataAccessInterface;
import use_case.free_draw.FreeDrawDataAccessInterface;
import use_case.open_project.OpenProjectDataAccessInterface;
import java.io.IOException;

/** One loaded-project map shared by Create, Open, Save, Draw and Import. */
public class WorkspaceProjectDataAccess extends SavedProjectsDataAccess
        implements CreateProjectDataAccessInterface, FreeDrawDataAccessInterface,
                   OpenProjectDataAccessInterface {
    private Project currentProject;
    private final SaveProjectDataAccess saveAccess = new SaveProjectDataAccess(this);

    public SaveProjectDataAccess getSaveAccess() { return saveAccess; }
    @Override public Project getCurrentProject() { return currentProject; }
    @Override public void setCurrentProject(Project project) {
        currentProject = project;
        if (project != null) { saveProject(project); }
    }
    @Override public void save(Project project) {
        saveProject(project);
        saveAccess.markDirty(project.getId());
    }
    @Override public Project loadSavedProject(String id) throws IOException {
        boolean alreadyLoaded = containsProject(id);
        Project project = super.loadSavedProject(id);
        if (project != null && !alreadyLoaded) { saveAccess.markSaved(id); }
        return project;
    }
}
