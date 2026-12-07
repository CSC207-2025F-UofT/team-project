package use_case.save_project;
import entity.Project;
import java.io.IOException;

public class SaveProjectInteractor implements SaveProjectInputBoundary{
    private final SaveProjectDataAccessInterface projectDataAccess;
    private final SaveProjectOutputBoundary presenter;

    public SaveProjectInteractor(SaveProjectDataAccessInterface projectDataAccess, SaveProjectOutputBoundary presenter){
        this.projectDataAccess = projectDataAccess;
        this.presenter = presenter;
    }

    public void execute(SaveProjectInputData inputData){
        String projectId = inputData.getProjectId();

        if (projectId == null || projectId.isBlank()){
            presenter.prepareFailView("Please open a project first");
            return;
        }
        Project project = projectDataAccess.getProject(projectId);

        if (project == null){
            presenter.prepareFailView("Project not found");
            return;
        }

        if(!projectDataAccess.needsSaving(projectId)){
            presenter.prepareSuccessView(new SaveProjectOutputData(project.getId(), project.getName(), false));
            return;
        }

        try {
            projectDataAccess.writeProject(project);
            projectDataAccess.markSaved(projectId);
            presenter.prepareSuccessView(new SaveProjectOutputData(project.getId(), project.getName(), true));
            }catch (IOException exception){
            presenter.prepareFailView("Could not save the project. Please try again.");
            }
        }
    }
