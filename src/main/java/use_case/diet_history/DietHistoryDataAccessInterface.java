package use_case.diet_history;

import entity.DailyFoodLog;
import entity.DailyMealPlan;

import java.time.LocalDate;

/**
 * Read-only repository operations required by Browse Diet History.
 */
public interface DietHistoryDataAccessInterface {

    /**
     * Retrieves the meal plan for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily meal plan
     */
    DailyMealPlan findPlanByDate(LocalDate date);

    /**
     * Retrieves the actual food log for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily food log
     */
    DailyFoodLog findLogByDate(LocalDate date);
}
