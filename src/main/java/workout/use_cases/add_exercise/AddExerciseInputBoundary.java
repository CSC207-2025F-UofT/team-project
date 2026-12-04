package workout.use_cases.add_exercise;

/**
 * Input Boundary for the Add Exercise Use Case.
 */
public interface AddExerciseInputBoundary {

    /**
     * Executes the Add Exercise Use Case.
     *
     * @param inputData the input data containing the selected exercise
     */
    void execute(AddExerciseInputData inputData);
}