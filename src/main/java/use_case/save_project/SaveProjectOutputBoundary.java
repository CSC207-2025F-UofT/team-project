package use_case.save_project;

public interface SaveProjectOutputBoundary {
    void prepareSuccessView(SaveProjectOutputData outputData);
    void prepareFailView(String errorMessage);
}
