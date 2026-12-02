package use_case.manage_layers;

public interface ManageLayersOutputBoundary {
    void prepareSuccessView(ManageLayersOutputData outputData);
    void prepareFailView(String errorMessage);
}

