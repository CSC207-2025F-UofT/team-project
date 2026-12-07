package use_case.goal.delete;

public class TestDeleteGoalPresenter implements DeleteGoalOutputBoundary {
    boolean successCalled;
    boolean failureCalled;
    String errorMessage;
    DeleteGoalOutputData receivedOutputData;

    @Override
    public void prepareSuccessView(DeleteGoalOutputData outputData) {
        successCalled = true;
        receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }

}
