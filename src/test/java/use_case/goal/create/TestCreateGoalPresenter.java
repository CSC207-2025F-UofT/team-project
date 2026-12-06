package use_case.goal.create;

public class TestCreateGoalPresenter implements CreateGoalOutputBoundary{
    boolean successCalled = false;
    boolean failureCalled = false;
    CreateGoalOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(CreateGoalOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
