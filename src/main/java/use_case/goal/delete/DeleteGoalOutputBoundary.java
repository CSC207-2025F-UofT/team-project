package use_case.goal.delete;


public interface DeleteGoalOutputBoundary {
    void prepareSuccessView(DeleteGoalOutputData outputData);

    void prepareFailView(String errorMessage);
}
