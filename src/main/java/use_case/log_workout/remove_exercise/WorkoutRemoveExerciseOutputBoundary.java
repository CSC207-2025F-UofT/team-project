package use_case.log_workout.remove_exercise;

/**
 * Output Boundary for the Remove Exercise Use Case.
 */
public interface WorkoutRemoveExerciseOutputBoundary {

    /**
     * Prepares the view with the updated workout draft after removing an exercise.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(WorkoutRemoveExerciseOutputData outputData);

    /**
     * Prepares the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}
