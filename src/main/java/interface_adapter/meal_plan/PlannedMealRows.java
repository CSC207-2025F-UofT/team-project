package interface_adapter.meal_plan;

import use_case.common.PlannedMeal;

import java.util.List;

/**
 * Writes planned meals into the meal plan state as plain strings. Shared by the
 * presenters that show the plan, so they fill the grid the same way.
 */
final class PlannedMealRows {

    private PlannedMealRows() {
    }

    /**
     * Replaces the planned meals in the state with the given ones.
     *
     * @param state        the meal plan state to update
     * @param plannedMeals every filled slot of the plan
     */
    static void write(MealPlanState state, List<PlannedMeal> plannedMeals) {
        state.clearPlannedMeals();
        for (PlannedMeal meal : plannedMeals) {
            state.setRecipeName(meal.getDay().name(), meal.getMealType().name(),
                    meal.getRecipeName());
        }
    }
}
