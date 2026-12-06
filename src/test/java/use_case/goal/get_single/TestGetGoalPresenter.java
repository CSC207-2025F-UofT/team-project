package use_case.goal.get_single;

public class TestGetGoalPresenter implements GetGoalOutputBoundary{
    boolean successCalled;
    boolean failureCalled;
    GetGoalOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(GetGoalOutputData outputData) {
        successCalled = true;
        receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
