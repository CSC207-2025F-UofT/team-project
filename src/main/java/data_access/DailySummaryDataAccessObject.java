package data_access;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.daily_summary.DailySummaryDataAccessInterface;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Provides read-only access to daily summary data.
 */
public class DailySummaryDataAccessObject
        implements DailySummaryDataAccessInterface {

    private final InMemoryMealPlanDataAccessObject mealPlanDataAccess;

    /**
     * Creates a daily summary data access adapter.
     *
     * @param mealPlanDataAccess the shared meal plan repository
     */
    public DailySummaryDataAccessObject(
            InMemoryMealPlanDataAccessObject mealPlanDataAccess) {

        this.mealPlanDataAccess =
                Objects.requireNonNull(mealPlanDataAccess);
    }

    @Override
    public DailyMealPlan findPlanByDate(LocalDate date) {
        return mealPlanDataAccess.findPlanByDate(date);
    }

    @Override
    public MealSchedule findScheduleByPlanId(String planId) {
        return mealPlanDataAccess.findScheduleByPlanId(planId);
    }

    @Override
    public DailyFoodLog findLogByDate(LocalDate date) {
        // TODO: Connect the shared food log repository
        // once the food recording use case is integrated.
        return null;
    }
}
