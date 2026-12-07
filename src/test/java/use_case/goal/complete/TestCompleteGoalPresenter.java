package use_case.goal.complete;

public class TestCompleteGoalPresenter implements CompleteGoalOutputBoundary{
    boolean successCalled;
    boolean failureCalled;
    CompleteGoalOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(CompleteGoalOutputData outputData) {
        successCalled = true;
        receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
