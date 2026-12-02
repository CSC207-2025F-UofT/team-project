package use_case.save_project;

public class SaveProjectInputData {
    private final String projectId;
    public SaveProjectInputData(String projectId){
        this.projectId = projectId;
    }

    public String getProjectId() {
        return projectId;
    }
}
