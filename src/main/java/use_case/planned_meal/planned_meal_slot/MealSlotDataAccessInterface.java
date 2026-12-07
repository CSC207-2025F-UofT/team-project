package use_case.planned_meal.planned_meal_slot;

import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.planned_meal.PlannedMealDataAccessException;

import java.time.LocalDate;

/** Storage operations shared by the add and remove meal-slot use cases. */
public interface MealSlotDataAccessInterface {
    DailyMealPlan findPlanByDate(LocalDate date) throws PlannedMealDataAccessException;

    MealSchedule findScheduleByPlanId(String planId) throws PlannedMealDataAccessException;

    /** Saves the plan and its schedule as one update. */
    void saveUpdatedPlanAndSchedule(DailyMealPlan plan, MealSchedule schedule)
            throws PlannedMealDataAccessException;
}
