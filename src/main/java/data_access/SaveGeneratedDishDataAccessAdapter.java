package data_access;

import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.edit_meal.PlannedMealDataAccessException;
import use_case.edit_meal.PlannedMealDataAccessInterface;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishDataAccessInterface;

import java.time.LocalDate;

/** Connects generated-dish saves to the application's shared Meal Planning repository. */
public final class SaveGeneratedDishDataAccessAdapter implements SaveGeneratedDishDataAccessInterface {
    private final PlannedMealDataAccessInterface mealPlans;

    public SaveGeneratedDishDataAccessAdapter(PlannedMealDataAccessInterface mealPlans) {
        this.mealPlans = mealPlans;
    }

    @Override
    public DailyMealPlan findPlanByDate(LocalDate date) throws PlannedMealDataAccessException {
        return mealPlans.findPlanByDate(date);
    }

    @Override
    public MealSchedule findScheduleByPlanId(String planId) throws PlannedMealDataAccessException {
        return mealPlans.findScheduleByPlanId(planId);
    }

    @Override
    public void saveUpdatedPlan(DailyMealPlan plan) throws PlannedMealDataAccessException {
        mealPlans.saveUpdatedPlan(plan);
    }
}
