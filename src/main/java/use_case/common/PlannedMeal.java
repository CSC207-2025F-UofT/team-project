package use_case.common;

import entity.MealPlan;
import entity.MealPlanEntry;
import entity.MealType;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

/**
 * One filled slot of the weekly plan, reduced to what the screen needs to show.
 * Shared by the use cases that present the plan (Add Meal to Plan, View Meal Plan),
 * so it lives in {@code use_case.common}.
 */
public class PlannedMeal {
    private final DayOfWeek day;
    private final MealType mealType;
    private final String recipeName;

    /**
     * Creates a planned meal.
     *
     * @param day        the day of the week
     * @param mealType   the meal slot
     * @param recipeName the name of the recipe in that slot
     */
    public PlannedMeal(DayOfWeek day, MealType mealType, String recipeName) {
        this.day = day;
        this.mealType = mealType;
        this.recipeName = recipeName;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public MealType getMealType() {
        return mealType;
    }

    public String getRecipeName() {
        return recipeName;
    }

    /**
     * Turns every filled slot of a plan into a planned meal, in the order the
     * entries were added.
     *
     * @param plan the weekly plan
     * @return a new list with one planned meal per entry
     */
    public static List<PlannedMeal> listFrom(MealPlan plan) {
        List<PlannedMeal> plannedMeals = new ArrayList<>();
        for (MealPlanEntry entry : plan.getEntries()) {
            plannedMeals.add(new PlannedMeal(entry.getDay(), entry.getMealType(),
                    entry.getRecipe().getName()));
        }
        return plannedMeals;
    }
}

