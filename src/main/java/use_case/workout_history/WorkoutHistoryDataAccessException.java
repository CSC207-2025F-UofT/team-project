package use_case.workout_history;

public class WorkoutHistoryDataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public WorkoutHistoryDataAccessException(String message) {
        super(message);
    }
    public WorkoutHistoryDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
