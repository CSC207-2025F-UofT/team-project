package use_case.actual_meal;

import entity.DailyFoodLog;

import java.time.LocalDate;

/**
 * Storage operations required by Actual Meal Management.
 */
public interface ActualMealDataAccessInterface {

    /**
     * Finds the actual food log for a date.
     *
     * @param date the date to retrieve
     * @return the log, or null when no log exists for the date
     * @throws ActualMealDataAccessException if the log cannot be read
     */
    DailyFoodLog findLogByDate(LocalDate date)
            throws ActualMealDataAccessException;

    /**
     * Creates or replaces the complete actual food log for its date.
     *
     * <p>The operation must be atomic: a failed save leaves the previously
     * committed log unchanged.</p>
     *
     * @param log the complete log to save
     * @throws ActualMealDataAccessException if the log cannot be saved
     */
    void saveLog(DailyFoodLog log)
            throws ActualMealDataAccessException;
}
