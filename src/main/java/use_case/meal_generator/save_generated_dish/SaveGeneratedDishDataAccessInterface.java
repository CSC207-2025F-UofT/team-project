package use_case.meal_generator.save_generated_dish;

import entity.DailyMealPlan;
import entity.FoodItem;
import entity.MealSchedule;
import use_case.edit_meal.PlannedMealDataAccessException;

import java.time.LocalDate;
import java.util.List;

/** The persistence operations required to save a generated dish. */
public interface SaveGeneratedDishDataAccessInterface {
    /** Returns the plan for the selected date, or null if it does not exist. */
    DailyMealPlan findPlanByDate(LocalDate date) throws PlannedMealDataAccessException;

    /** Returns the plan's schedule, or null if it does not exist. */
    MealSchedule findScheduleByPlanId(String planId) throws PlannedMealDataAccessException;

    void saveUpdatedPlan(DailyMealPlan plan) throws PlannedMealDataAccessException;

    /** Food Bank write used when confirming a generated dish. */
    @FunctionalInterface
    interface GeneratedIngredientStore {
        /** Saves new names together, skipping names already present, and returns how many were added. */
        int addMissingFoods(List<FoodItem> ingredients);
    }
}
