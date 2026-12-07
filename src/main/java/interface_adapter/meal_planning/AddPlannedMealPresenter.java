package interface_adapter.meal_planning;

import use_case.edit_meal.add.AddPlannedMealOutputBoundary;
import use_case.edit_meal.add.AddPlannedMealOutputData;
import use_case.edit_meal.LoadPlannedPortionsOutputData;
import use_case.edit_meal.PlannedPortionOption;

import java.util.Locale;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import use_case.edit_meal.add.AddPlannedMealOption;
import use_case.edit_meal.add.AddPlannedMealOptionsOutputData;

public class AddPlannedMealPresenter
        implements AddPlannedMealOutputBoundary {

    private final AddPlannedMealViewModel viewModel;

    public AddPlannedMealPresenter(
            AddPlannedMealViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void preparePortionsView(
            LoadPlannedPortionsOutputData outputData) {
        List<AddPlannedMealViewModel.PortionItem> items =
                new ArrayList<>();

        for (PlannedPortionOption portion :
                outputData.getPortions()) {
            items.add(new AddPlannedMealViewModel.PortionItem(
                    portion.getIndex(),
                    portion.getFoodName(),
                    portion.getGrams(),
                    portion.getCalories()));
        }

        viewModel.updatePortions(items);
    }

    @Override
    public void prepareOptionsView(
            AddPlannedMealOptionsOutputData outputData) {
        List<AddPlannedMealViewModel.OptionItem> slotItems =
                new ArrayList<>();
        for (AddPlannedMealOption option :
                outputData.getMealSlots()) {
            slotItems.add(new AddPlannedMealViewModel.OptionItem(
                    option.getId(), option.getName()));
        }

        List<AddPlannedMealViewModel.OptionItem> foodItems =
                new ArrayList<>();
        for (AddPlannedMealOption option :
                outputData.getFoods()) {
            foodItems.add(new AddPlannedMealViewModel.OptionItem(
                    option.getId(), option.getName()));
        }

        viewModel.updateOptions(slotItems, foodItems);
    }

    @Override
    public void prepareSuccessView(
            AddPlannedMealOutputData outputData) {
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