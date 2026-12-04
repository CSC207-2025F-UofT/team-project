package use_case.export_project;

import java.io.File;

public class ExportProjectInputData {
    private final String projectID;
    private final File destination;

    public ExportProjectInputData(String projectID, File destination) {
        this.projectID = projectID;
        this.destination = destination;
    }

    public String getProjectID() { return projectID; }
    public File getDestination() { return destination; }
}
