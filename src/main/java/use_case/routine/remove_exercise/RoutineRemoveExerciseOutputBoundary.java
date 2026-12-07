package use_case.routine.remove_exercise;

public interface RoutineRemoveExerciseOutputBoundary {
    void prepareSuccessView(RoutineRemoveExerciseOutputData outputData);

    void prepareFailView(String errorMessage);
}
