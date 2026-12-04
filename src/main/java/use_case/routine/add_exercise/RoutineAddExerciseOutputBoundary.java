package use_case.routine.add_exercise;

public interface RoutineAddExerciseOutputBoundary {
    void prepareSuccessView(RoutineAddExerciseOutputData outputData);

    void prepareFailView(String errorMessage);
}
