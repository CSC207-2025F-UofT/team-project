package use_case.view_meal_plan;

import use_case.common.PlannedMeal;

import java.util.List;

/**
 * Every meal in the weekly plan, as plain data for the presenter. Immutable.
 */
public class ViewMealPlanOutputData {
    private final List<PlannedMeal> plannedMeals;

    /**
     * Creates the output data from a copy of the given list.
     *
     * @param plannedMeals every filled slot of the plan
     */
    public ViewMealPlanOutputData(List<PlannedMeal> plannedMeals) {
        this.plannedMeals = List.copyOf(plannedMeals);
    }

    /**
     * Returns every filled slot of the plan.
     *
     * @return a read-only list, empty when nothing is planned
     */
    public List<PlannedMeal> getPlannedMeals() {
        return plannedMeals;
    }
}

