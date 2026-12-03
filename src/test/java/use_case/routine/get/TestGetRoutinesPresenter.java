package use_case.routine.get;

public class TestGetRoutinesPresenter implements GetRoutinesOutputBoundary{
    boolean successCalled = false;
    GetRoutinesOutputData receivedOutputData;

    @Override
    public void prepareSuccessView(GetRoutinesOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }
}
