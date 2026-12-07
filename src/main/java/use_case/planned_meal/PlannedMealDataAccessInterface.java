package use_case.planned_meal;

import entity.DailyMealPlan;
import java.util.List;
import entity.FoodItem;
import entity.MealSchedule;

import java.time.LocalDate;

public interface PlannedMealDataAccessInterface {

    // Return null when no plan exists for this date.
    DailyMealPlan findPlanByDate(LocalDate date)
            throws PlannedMealDataAccessException;
    List<FoodItem> findAllFoods()
            throws PlannedMealDataAccessException;
    // Return null when the plan has no associated schedule.
    MealSchedule findScheduleByPlanId(String planId)
            throws PlannedMealDataAccessException;

    // Return null when the food ID is not in the local Food Bank.
    FoodItem findFoodById(String foodId)
            throws PlannedMealDataAccessException;

    void saveUpdatedPlan(DailyMealPlan plan)
            throws PlannedMealDataAccessException;
}