package use_case.diet_history;

import entity.DailyFoodLog;
import entity.DailyMealPlan;

import java.time.LocalDate;

/**
 * Read-only repository operations required by Browse Diet History.
 */
public interface DietHistoryDataAccessInterface {

    DailyMealPlan findPlanByDate(LocalDate date);

    DailyFoodLog findLogByDate(LocalDate date);
}
