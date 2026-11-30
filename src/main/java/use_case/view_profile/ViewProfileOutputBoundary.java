package use_case.view_profile;

public interface ViewProfileOutputBoundary{
    void prepareSuccessView(ViewProfileOutputData outputData);
    void prepareFailView(String errorMessage);
}
