package use_case.routine.remove_exercise;

public class TestRemoveExercisePresenter implements RemoveExerciseOutputBoundary{
    boolean successCalled;
    boolean failureCalled;
    RemoveExerciseOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(RemoveExerciseOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
