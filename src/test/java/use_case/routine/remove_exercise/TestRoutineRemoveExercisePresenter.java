package use_case.routine.remove_exercise;

public class TestRoutineRemoveExercisePresenter implements RoutineRemoveExerciseOutputBoundary {
    boolean successCalled;
    boolean failureCalled;
    RoutineRemoveExerciseOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(RoutineRemoveExerciseOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
