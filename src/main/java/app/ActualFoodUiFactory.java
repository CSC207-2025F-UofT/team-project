package app;

import interface_adapter.actual_meal.AddActualFoodController;
import interface_adapter.actual_meal.AddActualFoodPresenter;
import interface_adapter.actual_meal.AddActualFoodViewModel;
import interface_adapter.actual_meal.RemoveActualFoodController;
import interface_adapter.actual_meal.RemoveActualFoodPresenter;
import interface_adapter.actual_meal.RemoveActualFoodViewModel;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.food.AddActualFoodInteractor;
import use_case.actual_meal.food.RemoveActualFoodInteractor;
import use_case.food_bank.FoodBankLookup;
import view.DailySummaryView;

import java.util.Objects;

/** Connects Actual food editing to the Daily Summary page. */
public final class ActualFoodUiFactory {
    private ActualFoodUiFactory() {
    }

    public static void configure(DailySummaryView view,
                                 ActualMealDataAccessInterface actualMeals,
                                 FoodBankLookup foodBank) {
        Objects.requireNonNull(view);
        AddActualFoodViewModel viewModel = new AddActualFoodViewModel();
        AddActualFoodController controller = new AddActualFoodController(
                new AddActualFoodInteractor(actualMeals, foodBank,
                        new AddActualFoodPresenter(viewModel)));
        view.configureActualFoodAdding(controller, viewModel);

        RemoveActualFoodViewModel removeViewModel = new RemoveActualFoodViewModel();
        RemoveActualFoodController removeController = new RemoveActualFoodController(
                new RemoveActualFoodInteractor(actualMeals,
                        new RemoveActualFoodPresenter(removeViewModel)));
        view.configureActualFoodRemoval(removeController, removeViewModel);
    }
}
