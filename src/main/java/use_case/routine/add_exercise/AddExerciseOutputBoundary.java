package use_case.routine.add_exercise;

public interface AddExerciseOutputBoundary {
    void prepareSuccessView(AddExerciseOutputData outputData);

    void prepareFailView(String errorMessage);
}
