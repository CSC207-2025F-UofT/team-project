package use_case.log_workout.discard_workout;

/**
 * Input Boundary for the Discard Workout Draft Use Case.
 */
public interface DiscardWorkoutDraftInputBoundary {

    /**
     * Executes the Discard Workout Draft Use Case.
     *
     * @param inputData the input data for discarding the workout draft
     */
    void execute(DiscardWorkoutDraftInputData inputData);
}