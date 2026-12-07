package use_case.goal.get_single;

public interface GetGoalOutputBoundary {
    void prepareSuccessView(GetGoalOutputData outputData);

    void prepareFailView(String errorMessage);
}
