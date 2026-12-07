package use_case.workout_history;

/**
 * Runtime exception thrown when workout history data cannot be accessed or loaded.
 */
public class WorkoutHistoryDataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code WorkoutHistoryDataAccessException} with a detail message.
     *
     * @param message the detail message explaining the failure
     */
    public WorkoutHistoryDataAccessException(String message) {
        super(message);
    }

    /**
     * Creates a new {@code WorkoutHistoryDataAccessException} with a detail message and cause.
     *
     * @param message the detail message explaining the failure
     * @param cause the underlying exception that caused this failure
     */
    public WorkoutHistoryDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
