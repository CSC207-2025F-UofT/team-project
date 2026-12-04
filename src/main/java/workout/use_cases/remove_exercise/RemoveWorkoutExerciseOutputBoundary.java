package workout.use_cases.remove_exercise;

/**
 * Output Boundary for the Remove WorkoutExercise Use Case.
 */
public interface RemoveWorkoutExerciseOutputBoundary {

    /**
     * Prepares the view with the updated workout draft after removing an exercise.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(RemoveWorkoutExerciseOutputData outputData);

    /**
     * Prepares the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}