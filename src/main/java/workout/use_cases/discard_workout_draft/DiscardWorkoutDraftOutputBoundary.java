package workout.use_cases.discard_workout_draft;

/**
 * Output Boundary for the Discard WorkoutDraft Use Case.
 */
public interface DiscardWorkoutDraftOutputBoundary {

    /**
     * Prepares the view after the workout draft has been successfully discarded.
     */
    void prepareSuccessView();

    /**
     * Prepares the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}