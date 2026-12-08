package interface_adapter.planned_meal.planned_portion.change_planned_portion;


import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionOutputData;

import java.util.Locale;
import java.util.Objects;

/** Formats the updated meal nutrition or an error for the shared view model. */
public class ChangePlannedPortionPresenter
        implements ChangePlannedPortionOutputBoundary {

    private final AddPlannedPortionViewModel viewModel;

    public ChangePlannedPortionPresenter(
            AddPlannedPortionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(
            ChangePlannedPortionOutputData outputData) {
        String message = String.format(
                Locale.US,
                "Portion updated. %s: %.1f kcal, "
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
