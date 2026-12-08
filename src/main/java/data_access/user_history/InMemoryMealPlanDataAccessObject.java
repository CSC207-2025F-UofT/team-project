package data_access.user_history;

import entity.DailyMealPlan;
import entity.MealSchedule;
import use_case.planned_meal.create_plan.CreatePlanDataAccessException;
import use_case.planned_meal.create_plan.CreatePlanDataAccessInterface;

import entity.FoodItem;
import entity.PlannedMeal;
import use_case.planned_meal.PlannedMealDataAccessException;
import use_case.planned_meal.PlannedMealDataAccessInterface;
import use_case.planned_meal.planned_meal_slot.MealSlotDataAccessInterface;
import use_case.food_bank.FoodBankLookupDataAccessInterface;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores daily plans and their schedules in process memory.
 * Food lookups are delegated to the supplied Food Bank data access object.
 */
public class InMemoryMealPlanDataAccessObject
        implements CreatePlanDataAccessInterface,
        PlannedMealDataAccessInterface,
        MealSlotDataAccessInterface {

    private final Map<LocalDate, DailyMealPlan> plansByDate =
            new HashMap<>();
    private final Map<String, MealSchedule> schedulesByPlanId =
            new HashMap<>();
    private final FoodBankLookupDataAccessInterface foodDataAccess;

    public InMemoryMealPlanDataAccessObject(
            FoodBankLookupDataAccessInterface foodDataAccess) {
        this.foodDataAccess = foodDataAccess;
    }
    @Override
    public List<FoodItem> findAllFoods() {
        return new ArrayList<>(
                foodDataAccess.getAllFoods());
    }
    @Override
    public synchronized DailyMealPlan findPlanByDate(LocalDate date) {
        return plansByDate.get(date);
    }

    @Override
    public synchronized MealSchedule findScheduleByPlanId(String planId) {
        return schedulesByPlanId.get(planId);
    }

    @Override
    public FoodItem findFoodById(String foodId) {
        return foodDataAccess.getFoodById(foodId);
    }

    @Override
    public synchronized void saveUpdatedPlan(DailyMealPlan plan)
            throws PlannedMealDataAccessException {
        if (plan == null) {
            throw new PlannedMealDataAccessException(
                    "Plan is required.");
        }

        DailyMealPlan existing = plansByDate.get(plan.getDate());
        if (existing == null
                || !existing.getId().equals(plan.getId())) {
            throw new PlannedMealDataAccessException(
                    "The plan to update does not exist.");
        }

        plansByDate.put(plan.getDate(), plan);
    }

    @Override
    public synchronized void saveUpdatedPlanAndSchedule(
            DailyMealPlan plan, MealSchedule schedule)
            throws PlannedMealDataAccessException {
        if (plan == null || schedule == null) {
            throw new PlannedMealDataAccessException(
                    "Plan and schedule are required.");
        }

        DailyMealPlan existing = plansByDate.get(plan.getDate());
        if (existing == null || !existing.getId().equals(plan.getId())
                || !schedulesByPlanId.containsKey(plan.getId())) {
            throw new PlannedMealDataAccessException(
                    "The plan and schedule to update do not exist.");
        }
        for (PlannedMeal meal : plan.getPlannedMeals()) {
            if (schedule.getSlotById(meal.getMealSlotId()) == null) {
                throw new PlannedMealDataAccessException(
                        "A planned meal has no matching slot.");
            }
        }

        plansByDate.put(plan.getDate(), plan);
        schedulesByPlanId.put(plan.getId(), schedule);
    }


    @Override
    public boolean existsByDate(LocalDate date) {
        return plansByDate.containsKey(date);
    }

    @Override
    public synchronized void save(DailyMealPlan plan, MealSchedule schedule)
            throws CreatePlanDataAccessException {
        if (plan == null || schedule == null) {
            throw new CreatePlanDataAccessException(
                    "Plan and schedule are required.");
        }
        if (existsByDate(plan.getDate())) {
            throw new CreatePlanDataAccessException(
                    "A plan already exists for this date.");
        }

        plansByDate.put(plan.getDate(), plan);
        schedulesByPlanId.put(plan.getId(), schedule);
    }
}
