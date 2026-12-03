package use_case.routine.remove_exercise;

public interface RemoveExerciseOutputBoundary {
    void prepareSuccessView(RemoveExerciseOutputData outputData);

    void prepareFailView(String errorMessage);
}
