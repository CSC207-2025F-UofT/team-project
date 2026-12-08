package interface_adapter.actual_meal.actual_portion.add_actual_portion;

import use_case.actual_meal.ActualFoodOption;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionOptionsOutputData;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionOutputBoundary;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Converts Actual food results into display text and choices. */
public final class AddActualPortionPresenter implements AddActualPortionOutputBoundary {
    private final AddActualPortionViewModel viewModel;

    public AddActualPortionPresenter(AddActualPortionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareFoodsView(AddActualPortionOptionsOutputData outputData) {
        List<AddActualPortionViewModel.FoodOption> choices = new ArrayList<>();
        for (ActualFoodOption food : outputData.getFoods()) {
            choices.add(new AddActualPortionViewModel.FoodOption(
                    food.getId(), food.getName()));
        }
        viewModel.showFoods(choices);
    }

    @Override
    public void prepareSuccessView(AddActualPortionOutputData outputData) {
        viewModel.showResult(outputData.getFoodName() + " added to "
                + outputData.getSlotName() + ".", true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
