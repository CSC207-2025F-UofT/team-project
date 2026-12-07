package data_access.meal_generator;

import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessInterface;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishDataAccessInterface;

import java.time.LocalDate;

/** Connects generated-dish saves to the application's shared Meal Planning repository. */
public final class SaveGeneratedDishDataAccessObject implements SaveGeneratedDishDataAccessInterface {
    private final PlannedMealDataAccessInterface mealPlans;

    public SaveGeneratedDishDataAccessObject(PlannedMealDataAccessInterface mealPlans) {
        this.mealPlans = mealPlans;
    }

    @Override
    public DailyMealPlan findPlanByDate(LocalDate date) throws PersistenceException {
        try {
            return mealPlans.findPlanByDate(date);
        } catch (PlannedMealDataAccessException exception) {
            throw new PersistenceException(exception);
        }
    }

    @Override
    public MealSchedule findScheduleByPlanId(String planId) throws PersistenceException {
        try {
            return mealPlans.findScheduleByPlanId(planId);
        } catch (PlannedMealDataAccessException exception) {
            throw new PersistenceException(exception);
        }
    }

    @Override
    public void saveUpdatedPlan(DailyMealPlan plan) throws PersistenceException {
        try {
            mealPlans.saveUpdatedPlan(plan);
        } catch (PlannedMealDataAccessException exception) {
            throw new PersistenceException(exception);
        }
    }
}
