package use_case.routine.get_single;

public class TestGetRoutinePresenter implements GetRoutineOutputBoundary {
    boolean successCalled = false;
    boolean failureCalled = false;
    GetRoutineOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(GetRoutineOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
