package use_case.activity_scheduling;

public interface CreateActivityOutputBoundary {

    void prepareSuccessView(
            CreateActivityOutputData outputData);

    void prepareFailView(String errorMessage);
}
