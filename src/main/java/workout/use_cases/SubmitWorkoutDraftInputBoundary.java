package workout.use_cases;

/**
 * Defines the input boundary for submitting a workout draft.
 */
public interface SubmitWorkoutDraftInputBoundary {

    /**
     * Submits the currently active workout draft.
     *
     * @param inputData the input data required to submit the draft
     */
    void execute(SubmitWorkoutDraftInputData inputData);
}
