package interface_adapter.actual_meal;

import use_case.actual_meal.food.ActualFoodOption;
import use_case.actual_meal.food.AddActualFoodOptionsOutputData;
import use_case.actual_meal.food.AddActualFoodOutputBoundary;
import use_case.actual_meal.food.AddActualFoodOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Converts Actual food results into display text and choices. */
public final class AddActualFoodPresenter implements AddActualFoodOutputBoundary {
    private final AddActualFoodViewModel viewModel;

    public AddActualFoodPresenter(AddActualFoodViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareFoodsView(AddActualFoodOptionsOutputData outputData) {
        List<AddActualFoodViewModel.FoodOption> choices = new ArrayList<>();
        for (ActualFoodOption food : outputData.getFoods()) {
            choices.add(new AddActualFoodViewModel.FoodOption(
                    food.getId(), food.getName()));
        }
        viewModel.showFoods(choices);
    }

    @Override
    public void prepareSuccessView(AddActualFoodOutputData outputData) {
        viewModel.showResult(outputData.getFoodName() + " added to "
                + outputData.getSlotName() + ".", true);
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.showResult(message, false);
    }
}
