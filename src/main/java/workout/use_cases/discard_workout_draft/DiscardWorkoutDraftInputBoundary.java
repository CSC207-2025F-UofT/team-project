package workout.use_cases.discard_workout_draft;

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