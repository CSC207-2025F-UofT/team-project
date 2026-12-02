package use_case.open_project;

import entity.Project;
import use_case.authentication.UserSession;
import java.io.IOException;

public class OpenProjectInteractor implements OpenProjectInputBoundary {
    private final OpenProjectDataAccessInterface dataAccess;
    private final OpenProjectOutputBoundary presenter;
    private final UserSession session;

    public OpenProjectInteractor(OpenProjectDataAccessInterface dataAccess,
            OpenProjectOutputBoundary presenter, UserSession session) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.session = session;
    }

    private boolean loggedIn() {
        if (session.getCurrentUser() == null) {
            presenter.prepareFailView("Please log in before opening a project.");
            return false;
        }
        return true;
    }

    @Override
    public void refreshProjects() {
        if (!loggedIn()) { return; }
        try {
            presenter.prepareProjectListView(dataAccess.listSavedProjects());
        } catch (IOException exception) {
            presenter.prepareFailView("Could not read the project bank: " + exception.getMessage());
        }
    }

    @Override
    public void execute(OpenProjectInputData inputData) {
        if (!loggedIn()) { return; }
        if (inputData == null || inputData.getProjectId() == null
                || inputData.getProjectId().isBlank()) {
            presenter.prepareFailView("Please select a project.");
            return;
        }
        try {
            Project project = dataAccess.loadSavedProject(inputData.getProjectId());
            if (project == null) {
                presenter.prepareFailView("This project is no longer in the project bank.");
                return;
            }
            // Fully construct display data before replacing the current project.
            OpenProjectOutputData result = new OpenProjectOutputData(project);
            dataAccess.setCurrentProject(project);
            presenter.prepareSuccessView(result);
        } catch (IOException exception) {
            presenter.prepareFailView("Could not open the project: " + exception.getMessage());
        }
    }
}
