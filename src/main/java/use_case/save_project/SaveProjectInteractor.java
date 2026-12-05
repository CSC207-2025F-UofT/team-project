package use_case.save_project;
import entity.Project;
import java.io.IOException;

public class SaveProjectInteractor implements SaveProjectInputBoundary{
    private final SaveProjectDataAccessInterface dataAccess;
    private final SaveProjectOutputBoundary presenter;

    public SaveProjectInteractor(SaveProjectDataAccessInterface dataAccess, SaveProjectOutputBoundary presenter){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    public void execute(SaveProjectInputData inputData){
        String projectId = inputData.getProjectId();

        if (projectId == null || projectId.isBlank()){
            presenter.prepareFailView("Please open a project first");
            return;
        }
        Project project = dataAccess.getProject(projectId);

        if (project == null){
            presenter.prepareFailView("Project not found");
            return;
        }

        if(!dataAccess.needsSaving(projectId)){
            presenter.prepareSuccessView(new SaveProjectOutputData(project.getId(), project.getName(), false));
            return;
        }

        try {
            dataAccess.writeProject(project);
            dataAccess.markSaved(projectId);
            presenter.prepareSuccessView(new SaveProjectOutputData(project.getId(), project.getName(), true));
            }catch (IOException exception){
            presenter.prepareFailView("Could not save the project. Please try again.");
            }
        }
    }

