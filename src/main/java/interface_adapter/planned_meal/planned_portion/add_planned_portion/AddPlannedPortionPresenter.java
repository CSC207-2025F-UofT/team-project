package interface_adapter.planned_meal.planned_portion.add_planned_portion;

import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionOutputBoundary;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionOutputData;
import use_case.planned_meal.LoadPlannedPortionsOutputData;
import use_case.planned_meal.PlannedPortionOption;

import java.util.Locale;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionOption;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionOptionsOutputData;

/** Converts Planned portion options and results into display state. */
public class AddPlannedPortionPresenter
        implements AddPlannedPortionOutputBoundary {

    private final AddPlannedPortionViewModel viewModel;

    public AddPlannedPortionPresenter(
            AddPlannedPortionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void preparePortionsView(
            LoadPlannedPortionsOutputData outputData) {
        List<AddPlannedPortionViewModel.PortionItem> items =
                new ArrayList<>();

        for (PlannedPortionOption portion :
                outputData.getPortions()) {
            items.add(new AddPlannedPortionViewModel.PortionItem(
                    portion.getIndex(),
                    portion.getFoodName(),
                    portion.getGrams(),
                    portion.getCalories()));
        }

        viewModel.updatePortions(items);
    }

    @Override
    public void prepareOptionsView(
            AddPlannedPortionOptionsOutputData outputData) {
        List<AddPlannedPortionViewModel.OptionItem> slotItems =
                new ArrayList<>();
        for (AddPlannedPortionOption option :
                outputData.getMealSlots()) {
            slotItems.add(new AddPlannedPortionViewModel.OptionItem(
                    option.getId(), option.getName()));
        }

        List<AddPlannedPortionViewModel.OptionItem> foodItems =
                new ArrayList<>();
        for (AddPlannedPortionOption option :
                outputData.getFoods()) {
            foodItems.add(new AddPlannedPortionViewModel.OptionItem(
                    option.getId(), option.getName()));
        }

        viewModel.updateOptions(slotItems, foodItems);
    }

    @Override
    public void prepareSuccessView(
            AddPlannedPortionOutputData outputData) {
        String message = String.format(
                Locale.US,
                "Food added. %s: %.1f kcal, %.1f g protein.",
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
