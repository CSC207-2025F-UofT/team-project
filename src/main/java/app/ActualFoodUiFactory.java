package app;

import interface_adapter.actual_meal.AddActualFoodController;
import interface_adapter.actual_meal.AddActualFoodPresenter;
import interface_adapter.actual_meal.AddActualFoodViewModel;
import use_case.actual_meal.ActualMealDataAccessInterface;
import use_case.actual_meal.food.AddActualFoodInteractor;
import use_case.food_bank.FoodBankLookup;
import view.DailySummaryView;

import java.util.Objects;

/** Connects Actual food addition to the Daily Summary page. */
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
    }
}
