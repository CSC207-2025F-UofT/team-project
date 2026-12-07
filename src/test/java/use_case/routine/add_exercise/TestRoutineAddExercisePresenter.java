package use_case.routine.add_exercise;

public class TestRoutineAddExercisePresenter implements RoutineAddExerciseOutputBoundary {
    boolean successCalled;
    boolean failureCalled;
    RoutineAddExerciseOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(RoutineAddExerciseOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
