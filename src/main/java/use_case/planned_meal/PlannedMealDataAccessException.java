package use_case.planned_meal;

/** Indicates that a Planned meal record could not be read or saved. */
public class PlannedMealDataAccessException extends Exception {

    public PlannedMealDataAccessException(String message) {
        super(message);
    }

    public PlannedMealDataAccessException(
            String message, Throwable cause) {
        super(message, cause);
    }
}
