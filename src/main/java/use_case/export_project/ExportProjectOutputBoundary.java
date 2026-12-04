package use_case.export_project;

public interface ExportProjectOutputBoundary {
    void prepareSuccessView(ExportProjectOutputData outputData);
    void prepareFailView(String errorMessage);
}