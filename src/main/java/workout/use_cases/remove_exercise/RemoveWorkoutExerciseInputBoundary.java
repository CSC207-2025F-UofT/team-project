package workout.use_cases.remove_exercise;

/**
 * Input Boundary for the Remove WorkoutExercise Use Case.
 */
public interface RemoveWorkoutExerciseInputBoundary {

    /**
     * Executes the Remove WorkoutExercise Use Case.
     *
     * @param inputData the input data containing the index of the WorkoutExercise to remove
     */
    void execute(RemoveWorkoutExerciseInputData inputData);
}