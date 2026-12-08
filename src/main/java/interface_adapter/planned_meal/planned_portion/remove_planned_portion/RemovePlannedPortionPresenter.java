package interface_adapter.planned_meal.planned_portion.remove_planned_portion;

import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionOutputData;

import java.util.Locale;
import java.util.Objects;

/** Formats the remaining meal nutrition after a Planned portion is removed. */
public class RemovePlannedPortionPresenter
        implements RemovePlannedPortionOutputBoundary {

    private final AddPlannedPortionViewModel viewModel;

    public RemovePlannedPortionPresenter(
            AddPlannedPortionViewModel viewModel) {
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
