package use_case.exercise.get_exercise_instructions;

public interface GetExerciseInstructionsInputBoundary {
    /**
     * Executes the Get Exercise Instructions Use Case.
     *
     * @param inputData the input data containing the search query
     */
    void execute(GetExerciseInstructionsInputData inputData);
}
