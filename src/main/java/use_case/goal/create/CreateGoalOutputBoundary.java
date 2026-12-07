package use_case.goal.create;

public interface CreateGoalOutputBoundary {
    void prepareSuccessView(CreateGoalOutputData outputData);

    void prepareFailView(String errorMessage);
}
