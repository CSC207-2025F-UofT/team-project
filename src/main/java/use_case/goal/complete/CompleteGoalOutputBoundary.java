package use_case.goal.complete;

public interface CompleteGoalOutputBoundary {
    void prepareSuccessView(CompleteGoalOutputData outputData);

    void prepareFailView(String errorMessage);
}
