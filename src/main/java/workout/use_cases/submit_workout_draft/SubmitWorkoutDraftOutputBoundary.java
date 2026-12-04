package workout.use_cases.submit_workout_draft;

/**
 * Defines the output boundary for submitting a workout draft.
 */
public interface SubmitWorkoutDraftOutputBoundary {

    /**
     * Prepares the success view after a workout draft has been submitted.
     *
     * @param outputData the data containing the submitted workout
     */
    void prepareSuccessView(SubmitWorkoutDraftOutputData outputData);

    /**
     * Prepares the failure view when a workout draft cannot be submitted.
     *
     * @param errorMessage the explanation of why submission failed
     */
    void prepareFailView(String errorMessage);
}
