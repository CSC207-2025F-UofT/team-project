package use_case.daily_summary;

import entity.DailyMealPlan;
import entity.DailyFoodLog;
import entity.MealSchedule;

import java.time.LocalDate;

/**
 * Read-only data access operations required
 * to retrieve a daily nutritional summary.
 */
public interface DailySummaryDataAccessInterface {

    /**
     * Retrieves the meal plan for the selected date.
     *
     * @param date the selected date
     * @return the daily meal plan, or null if none exists
     */
    DailyMealPlan findPlanByDate(LocalDate date);

    /**
     * Retrieves the actual food log for the selected date.
     *
     * @param date the selected date
     * @return the daily food log, or null if none exists
     */
    DailyFoodLog findLogByDate(LocalDate date);

    /**
     * Retrieves the meal schedule associated with a plan.
     *
     * @param planId the ID of the daily meal plan
     * @return the meal schedule, or null if none exists
     */
    MealSchedule findScheduleByPlanId(String planId);
}