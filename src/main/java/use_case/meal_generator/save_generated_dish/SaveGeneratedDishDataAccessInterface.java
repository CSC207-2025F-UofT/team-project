package use_case.meal_generator.save_generated_dish;

import entity.DailyMealPlan;
import entity.MealSchedule;

import java.time.LocalDate;

/** The meal-plan operations required to save a generated dish. */
public interface SaveGeneratedDishDataAccessInterface {
    /** Returns the plan for the selected date, or null if it does not exist. */
    DailyMealPlan findPlanByDate(LocalDate date) throws PersistenceException;

    /** Returns the plan's schedule, or null if it does not exist. */
    MealSchedule findScheduleByPlanId(String planId) throws PersistenceException;

    /**
     * Persists an update to an existing daily meal plan.
     *
     * @param plan the updated meal plan to save
     * @throws PersistenceException if the update cannot be saved
     */
    void saveUpdatedPlan(DailyMealPlan plan) throws PersistenceException;

    /** A failure reported by the adapter for the selected plan or its schedule. */
    final class PersistenceException extends Exception {
        public PersistenceException(Throwable cause) {
            super(cause);
        }
    }
}
