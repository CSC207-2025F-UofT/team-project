package use_case.log_workout.remove_exercise;

/**
 * Input Boundary for the Remove Exercise Use Case.
 */
public interface WorkoutRemoveExerciseInputBoundary {

    /**
     * Executes the Remove Exercise Use Case.
     *
     * @param inputData the input data containing the index of the exercise to remove
     */
    void execute(WorkoutRemoveExerciseInputData inputData);
}
