package interface_adapter.meal_plan;

import use_case.view_meal_plan.ViewMealPlanOutputBoundary;
import use_case.view_meal_plan.ViewMealPlanOutputData;

/**
 * Shows the stored weekly plan on the meal plan screen.
 */
public class ViewMealPlanPresenter implements ViewMealPlanOutputBoundary {
    private final MealPlanViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the meal plan view model to update
     */
    public ViewMealPlanPresenter(MealPlanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewMealPlanOutputData outputData) {
        PlannedMealRows.write(viewModel.getState(), outputData.getPlannedMeals());
        viewModel.notifyStateChanged();
    }
}

