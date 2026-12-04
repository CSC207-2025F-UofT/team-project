package workout.use_cases.reorder_exercise;

/**
 * Output Boundary for the Reorder WorkoutExercises Use Case.
 */
public interface ReorderWorkoutExercisesOutputBoundary {

    /**
     * Prepares the success view after the WorkoutExercises have been reordered.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(ReorderWorkoutExercisesOutputData outputData);

    /**
     * Prepares the failure view if the WorkoutExercises could not be reordered.
     *
     * @param errorMessage the explanation of why the operation failed
     */
    void prepareFailView(String errorMessage);
}