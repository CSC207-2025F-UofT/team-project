package use_case.save_project;

import entity.Project;
import java.io.IOException;

public interface SaveProjectDataAccessInterface {
    Project getProject(String projectId);
    boolean needsSaving(String projectId);
    void writeProject(Project project) throws IOException;
    void markSaved(String projectId);
    void markDirty(String projectId);
}
