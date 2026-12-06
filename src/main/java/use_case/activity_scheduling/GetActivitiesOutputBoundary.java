package use_case.activity_scheduling;

public interface GetActivitiesOutputBoundary {

    void prepareSuccessView(
            GetActivitiesOutputData outputData);

    void prepareFailView(String errorMessage);
}
