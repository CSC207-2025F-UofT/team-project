package use_case.workout_history;

/**
 * Input boundary for the workout history use case.
 */
public interface WorkoutHistoryInputBoundary {
    /**
     * Executes the workout history use case with the given input parameters.
     *
     * @param inputData the search and sort criteria for loading workout history
     */
    void execute(WorkoutHistoryInputData inputData);
}
