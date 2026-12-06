package use_case.open_project;

import entity.Project;
import java.io.IOException;
import java.util.List;

public interface OpenProjectDataAccessInterface {
    List<SavedProjectSummary> listSavedProjects() throws IOException;
    Project loadSavedProject(String projectId) throws IOException;
    void setCurrentProject(Project project);
}
