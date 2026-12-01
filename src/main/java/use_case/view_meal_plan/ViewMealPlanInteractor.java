package use_case.view_meal_plan;

import use_case.common.PlannedMeal;

/**
 * Shows the weekly plan as it is stored, for example when the meal plan screen
 * opens after the app restarts.
 */
public class ViewMealPlanInteractor implements ViewMealPlanInputBoundary {
    private final ViewMealPlanDataAccessInterface planDataAccess;
    private final ViewMealPlanOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param planDataAccess where the weekly plan is read from
     * @param presenter      receives the plan
     */
    public ViewMealPlanInteractor(ViewMealPlanDataAccessInterface planDataAccess,
                                  ViewMealPlanOutputBoundary presenter) {
        this.planDataAccess = planDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        presenter.prepareSuccessView(
                new ViewMealPlanOutputData(PlannedMeal.listFrom(planDataAccess.getMealPlan())));
    }
}

