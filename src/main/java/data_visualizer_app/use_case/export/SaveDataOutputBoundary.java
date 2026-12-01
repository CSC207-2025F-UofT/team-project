package data_visualizer_app.use_case.export;

public interface SaveDataOutputBoundary {
    void prepareSuccessView(SaveDataOutputData outputData);
    void prepareFailView(String errorMessage);
}
