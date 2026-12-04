package workout.use_cases.reorder_exercise;

/**
 * Input Boundary for the Reorder WorkoutExercises Use Case.
 */
public interface ReorderWorkoutExercisesInputBoundary {

    /**
     * Executes the Reorder WorkoutExercises Use Case.
     *
     * @param inputData the input data containing the current and new indices
     */
    void execute(ReorderWorkoutExercisesInputData inputData);
}