package workout.use_cases;

/**
 * Input Boundary for the Discard WorkoutDraft Use Case.
 */
public interface DiscardWorkoutDraftInputBoundary {

    /**
     * Executes the Discard WorkoutDraft Use Case.
     *
     * @param inputData the input data for discarding the workout draft
     */
    void execute(DiscardWorkoutDraftInputData inputData);
}