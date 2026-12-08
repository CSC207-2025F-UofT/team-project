package data_access.user_history;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.actual_meal.ActualMealDataAccessException;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.daily_summary.DailySummaryDataAccessInterface;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Provides read-only access to daily summary data.
 */
public class DailySummaryDataAccessObject
        implements DailySummaryDataAccessInterface {

    private final InMemoryMealPlanDataAccessObject mealPlanDataAccess;
    private final ActualMealDataAccessInterface actualMealDataAccess;

    /** Constructs an in-memory summary without an Actual repository. */
    public DailySummaryDataAccessObject(
            InMemoryMealPlanDataAccessObject mealPlanDataAccess) {
        this.mealPlanDataAccess = Objects.requireNonNull(mealPlanDataAccess);
        this.actualMealDataAccess = null;
    }

    /**
     * Creates a daily summary data access adapter.
     *
     * @param mealPlanDataAccess the shared meal plan repository
     * @param actualMealDataAccess the shared actual meal repository
     */
    public DailySummaryDataAccessObject(
            InMemoryMealPlanDataAccessObject mealPlanDataAccess,
            ActualMealDataAccessInterface actualMealDataAccess) {

        this.mealPlanDataAccess =
                Objects.requireNonNull(mealPlanDataAccess);
        this.actualMealDataAccess =
                Objects.requireNonNull(actualMealDataAccess);
    }

    /**
     * Retrieves the meal plan for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily meal plan
     */
    @Override
    public DailyMealPlan findPlanByDate(LocalDate date) {
        return mealPlanDataAccess.findPlanByDate(date);
    }

    /**
     * Retrieves the schedule associated with a meal plan.
     *
     * @param planId the meal plan identifier
     * @return the resulting meal schedule
     */
    @Override
    public MealSchedule findScheduleByPlanId(String planId) {
        return mealPlanDataAccess.findScheduleByPlanId(planId);
    }

    /**
     * Retrieves the actual food log for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily food log
     */
    @Override
    public DailyFoodLog findLogByDate(LocalDate date) {
        if (actualMealDataAccess == null) {
            return null;
        }
        try {
            return actualMealDataAccess.findLogByDate(date);
        } catch (ActualMealDataAccessException exception) {
            throw new IllegalStateException(
                    "Unable to load actual meals for the daily summary.", exception);
        }
    }
}
