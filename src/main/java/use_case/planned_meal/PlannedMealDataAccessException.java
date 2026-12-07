package use_case.planned_meal;

public class PlannedMealDataAccessException extends Exception {

    public PlannedMealDataAccessException(String message) {
        super(message);
    }

    public PlannedMealDataAccessException(
            String message, Throwable cause) {
        super(message, cause);
    }
}