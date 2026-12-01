package use_case.view_meal_plan;

import entity.MealPlan;

/**
 * What the View Meal Plan use case needs from plan storage.
 */
public interface ViewMealPlanDataAccessInterface {

    /**
     * Returns the user's current weekly plan.
     *
     * @return the plan; an empty plan if nothing is planned, never null
     */
    MealPlan getMealPlan();
}
