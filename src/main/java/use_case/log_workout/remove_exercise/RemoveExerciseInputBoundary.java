package use_case.log_workout.remove_exercise;

/**
 * Input Boundary for the Remove Exercise Use Case.
 */
public interface RemoveExerciseInputBoundary {

    /**
     * Executes the Remove Exercise Use Case.
     *
     * @param inputData the input data containing the index of the exercise to remove
     */
    void execute(RemoveExerciseInputData inputData);
}
