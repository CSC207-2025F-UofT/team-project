package interface_adapter.meal_plan;

import use_case.view_meal_plan.ViewMealPlanInputBoundary;

/**
 * Asks the View Meal Plan use case to show the stored plan.
 */
public class ViewMealPlanController {
    private final ViewMealPlanInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the View Meal Plan use case
     */
    public ViewMealPlanController(ViewMealPlanInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Shows the stored weekly plan.
     */
    public void execute() {
        interactor.execute();
    }
}

