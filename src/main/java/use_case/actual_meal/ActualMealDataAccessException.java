package use_case.actual_meal;

/**
 * Indicates that an actual food log could not be read or saved.
 */
public class ActualMealDataAccessException extends Exception {

    private static final long serialVersionUID = 1L;

    public ActualMealDataAccessException(String message) {
        super(message);
    }

    public ActualMealDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
