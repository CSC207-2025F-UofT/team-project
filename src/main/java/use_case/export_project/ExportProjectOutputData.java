package use_case.export_project;

public class ExportProjectOutputData {
    private final String exportedPath;

    public ExportProjectOutputData(String exportedPath) {
        this.exportedPath = exportedPath;
    }

    public String getExportedPath() { return exportedPath; }
}