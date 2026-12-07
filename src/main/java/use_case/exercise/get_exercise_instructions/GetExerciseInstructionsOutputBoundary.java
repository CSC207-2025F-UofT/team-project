package use_case.exercise.get_exercise_instructions;

import use_case.exercise.search_exercise.SearchExerciseOutputData;

public interface GetExerciseInstructionsOutputBoundary {
    void prepareSuccessView(GetExerciseInstructionsOutputData outputData);

    void prepareFailView(String errorMessage);
}
