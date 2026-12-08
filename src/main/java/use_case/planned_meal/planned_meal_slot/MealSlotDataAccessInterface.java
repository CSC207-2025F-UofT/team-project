package use_case.planned_meal.planned_meal_slot;

import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.planned_meal.PlannedMealDataAccessException;

import java.time.LocalDate;

/** Storage operations shared by the add and remove meal-slot use cases. */
public interface MealSlotDataAccessInterface {
    /**
     * Finds the daily plan whose schedule will be edited.
     *
     * @param date date of the plan
     * @return the plan, or null if none exists for the date
     * @throws PlannedMealDataAccessException if the plan cannot be read
     */
    DailyMealPlan findPlanByDate(LocalDate date) throws PlannedMealDataAccessException;

    /**
     * Finds the ordered meal slots associated with a plan.
     *
     * @param planId ID of the daily plan
     * @return the schedule, or null if none exists for the plan
     * @throws PlannedMealDataAccessException if the schedule cannot be read
     */
    MealSchedule findScheduleByPlanId(String planId) throws PlannedMealDataAccessException;

    /**
     * Saves the updated plan and schedule together so they stay consistent.
     *
     * @param plan daily plan with its current planned meals
     * @param schedule ordered slots belonging to the plan
     * @throws PlannedMealDataAccessException if the update cannot be saved
     */
    void saveUpdatedPlanAndSchedule(DailyMealPlan plan, MealSchedule schedule)
            throws PlannedMealDataAccessException;
}
