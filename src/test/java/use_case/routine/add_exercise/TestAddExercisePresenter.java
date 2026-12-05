package use_case.routine.add_exercise;

public class TestAddExercisePresenter implements AddExerciseOutputBoundary{
    boolean successCalled;
    boolean failureCalled;
    AddExerciseOutputData receivedOutputData;
    String errorMessage;

    @Override
    public void prepareSuccessView(AddExerciseOutputData outputData) {
        successCalled = true;
        this.receivedOutputData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failureCalled = true;
        this.errorMessage = errorMessage;
    }
}
