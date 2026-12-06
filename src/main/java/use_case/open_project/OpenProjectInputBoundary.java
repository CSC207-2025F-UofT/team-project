package use_case.open_project;

public interface OpenProjectInputBoundary {
    void refreshProjects();
    void execute(OpenProjectInputData inputData);
}
