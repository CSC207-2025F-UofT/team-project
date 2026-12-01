package use_case.daily_summary;

import entity.DailyMealPlan;
import entity.DailyFoodLog;
import entity.MealSchedule;

import java.time.LocalDate;

/**
 * Data access interface for the daily summary use case.
 */
public interface DailySummaryDataAccessInterface {

    DailyMealPlan findPlanByDate(LocalDate date);

    DailyFoodLog findLogByDate(LocalDate date);

    MealSchedule findScheduleByPlanId(String planId);
}