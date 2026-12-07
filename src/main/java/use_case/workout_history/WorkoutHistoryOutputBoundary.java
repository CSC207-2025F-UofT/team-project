package use_case.workout_history;

/**
 * Output boundary for the workout history use case.
 */
public interface WorkoutHistoryOutputBoundary {
    /**
     * Displays the filtered and sorted workout history.
     *
     * @param outputData the output data containing the workout history entries
     */
    void prepareSuccessView(WorkoutHistoryOutputData outputData);

    /**
     * Displays an error message when workout history cannot be loaded.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}
