package use_case.goal.get;

public class TestGetGoalsPresenter implements GetGoalsOutputBoundary{
    boolean successCalled = false;
    GetGoalsOutputData receivedOutputData;

    @Override
    public void prepareSuccessView(GetGoalsOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }
}
