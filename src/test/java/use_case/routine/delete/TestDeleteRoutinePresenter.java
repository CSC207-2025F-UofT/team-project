package use_case.routine.delete;


public class TestDeleteRoutinePresenter implements DeleteRoutineOutputBoundary{
    boolean successCalled;
    boolean failureCalled;
    DeleteRoutineOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(DeleteRoutineOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String error) {
        failureCalled = true;
        this.errorMessage = error;
    }
}
