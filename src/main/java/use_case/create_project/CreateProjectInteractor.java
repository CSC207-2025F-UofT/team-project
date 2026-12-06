package use_case.create_project;

import entity.Project;
import use_case.authentication.UserSession;

public class CreateProjectInteractor implements CreateProjectInputBoundary {
    private final CreateProjectDataAccessInterface dataAccess;
    private final CreateProjectOutputBoundary presenter;
    private final UserSession userSession;

    public CreateProjectInteractor(CreateProjectDataAccessInterface dataAccess,
                                   CreateProjectOutputBoundary presenter,
                                   UserSession userSession){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.userSession = userSession;
    }

    public void execute(CreateProjectInputData inputData) {
        if (userSession.getCurrentUser() == null) {
            presenter.prepareFailView(
                    "Please log in before creating a project."
            );
            return;
        }
        int width = inputData.getWidth();
        int height = inputData.getHeight();
        if (width <= 0 || height <= 0) {
            presenter.prepareFailView("Canvas's dimensions must be positive.");
            return;
        }

        String localName = inputData.getProjectName();
        if (localName == null || localName.isBlank()) {
            presenter.prepareFailView("Project's name can not be blank. ");
            return;
        }

        Project project = new Project(localName);
        project.getCanvas().resize(width, height);

        dataAccess.setCurrentProject(project);

        CreateProjectOutputData outputData = new CreateProjectOutputData(
                project.getId(),
                project.getName(),
                project.getCanvas().getWidth(),
                project.getCanvas().getHeight()
        );

        presenter.prepareSuccessView(outputData);
    }
}
