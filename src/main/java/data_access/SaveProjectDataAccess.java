package data_access;

import entity.Project;
import use_case.LoadedProjectDataAccessInterface;
import use_case.save_project.SaveProjectDataAccessInterface;
import java.io.IOException;

/** Compatibility adapter. File writing and dirty state belong to SavedProjectsDataAccess. */
@Deprecated
public class SaveProjectDataAccess implements SaveProjectDataAccessInterface {
    private final LoadedProjectDataAccessInterface loadedProjects;
    private final SavedProjectsDataAccess persistence;

    public SaveProjectDataAccess(LoadedProjectDataAccessInterface loadedProjects) {
        this.loadedProjects = java.util.Objects.requireNonNull(loadedProjects);
        this.persistence = loadedProjects instanceof SavedProjectsDataAccess
                ? (SavedProjectsDataAccess) loadedProjects : new SavedProjectsDataAccess();
    }
    @Override public Project getProject(String id) { return loadedProjects.getProject(id); }
    @Override public boolean needsSaving(String id) { return persistence.needsSaving(id); }
    @Override public void markSaved(String id) { persistence.markSaved(id); }
    @Override public void markDirty(String id) { persistence.markDirty(id); }
    @Override public void writeProject(Project project) throws IOException { persistence.writeProject(project); }
}
