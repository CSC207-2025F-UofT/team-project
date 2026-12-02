package use_case.save_project;

public class SaveProjectOutputData {
    private final String projectId;
    private final String projectName;
    private final boolean saved;

    public SaveProjectOutputData(String projectId, String projectName, boolean saved){
        this.projectId = projectId;
        this.projectName = projectName;
        this.saved = saved;
    }

    public String getProjectId(){
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public boolean isSaved() {
        return saved;
    }
}
