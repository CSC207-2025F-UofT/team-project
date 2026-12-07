package interface_adapter.edit_planned_meal;

import interface_adapter.meal_planning.AddPlannedMealViewModel;
import use_case.edit_meal.remove.RemovePlannedPortionOutputBoundary;
import use_case.edit_meal.remove.RemovePlannedPortionOutputData;

import java.util.Locale;
import java.util.Objects;

public class RemovePlannedPortionPresenter
        implements RemovePlannedPortionOutputBoundary {

    private final AddPlannedMealViewModel viewModel;

    public RemovePlannedPortionPresenter(
            AddPlannedMealViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(
            RemovePlannedPortionOutputData outputData) {
        String message = String.format(
                Locale.US,
                "Food removed. %s: %.1f kcal, "
                        + "%.1f g protein.",
                outputData.isComplete() ? "Meal total" : "Partial meal total",
                outputData.getCalories(),
                outputData.getProtein());
        viewModel.update(message, true);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(errorMessage, false);
    }
}