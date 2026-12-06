package interface_adapter.open_project;

import use_case.open_project.OpenProjectInputBoundary;
import use_case.open_project.OpenProjectInputData;

public class OpenProjectController {
    private final OpenProjectInputBoundary interactor;
    public OpenProjectController(OpenProjectInputBoundary interactor) { this.interactor = interactor; }
    public void refreshProjects() { interactor.refreshProjects(); }
    public void execute(String projectId) { interactor.execute(new OpenProjectInputData(projectId)); }
}
