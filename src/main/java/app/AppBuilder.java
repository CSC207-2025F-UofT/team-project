package app;

import data_access.InMemoryFoodDataAccessObject;
import data_access.InMemoryMealPlanDataAccessObject;
import interface_adapter.add_food.AddFoodController;
import interface_adapter.add_food.AddFoodPresenter;
import interface_adapter.add_food.AddFoodViewModel;
import interface_adapter.edit_planned_meal.ChangePlannedPortionController;
import interface_adapter.edit_planned_meal.ChangePlannedPortionPresenter;
import interface_adapter.edit_planned_meal.SwapPlannedMealsController;
import interface_adapter.edit_planned_meal.SwapPlannedMealsPresenter;
import interface_adapter.meal_planning.AddPlannedMealController;
import interface_adapter.meal_planning.AddPlannedMealPresenter;
import interface_adapter.meal_planning.AddPlannedMealViewModel;
import interface_adapter.meal_planning.CreatePlanController;
import interface_adapter.meal_planning.CreatePlanPresenter;
import interface_adapter.meal_planning.CreatePlanViewModel;
import interface_adapter.view_food_bank.ViewFoodBankController;
import interface_adapter.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.view_food_bank.ViewFoodBankViewModel;
import use_case.add_food.AddFoodInputBoundary;
import use_case.add_food.AddFoodInteractor;
import use_case.add_food.AddFoodOutputBoundary;
import use_case.edit_meal.change.ChangePlannedPortionInputBoundary;
import use_case.edit_meal.change.ChangePlannedPortionInteractor;
import use_case.edit_meal.change.ChangePlannedPortionOutputBoundary;
import use_case.edit_meal.add.AddPlannedMealInputBoundary;
import use_case.edit_meal.add.AddPlannedMealInteractor;
import use_case.edit_meal.add.AddPlannedMealOutputBoundary;
import use_case.create_plan.CreatePlanInputBoundary;
import use_case.create_plan.CreatePlanInteractor;
import use_case.create_plan.CreatePlanOutputBoundary;
import use_case.view_food_bank.ViewFoodBankInputBoundary;
import use_case.view_food_bank.ViewFoodBankInteractor;
import use_case.view_food_bank.ViewFoodBankOutputBoundary;
import interface_adapter.edit_planned_meal.RemovePlannedPortionController;
import interface_adapter.edit_planned_meal.RemovePlannedPortionPresenter;
import use_case.edit_meal.remove.RemovePlannedPortionInputBoundary;
import use_case.edit_meal.remove.RemovePlannedPortionInteractor;
import use_case.edit_meal.remove.RemovePlannedPortionOutputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsInputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsInteractor;
import view.AddFoodView;
import view.AddPlannedMealView;
import view.CreatePlanView;
import view.FoodBankView;

public class AppBuilder {

    private final InMemoryFoodDataAccessObject foodDataAccess;
    private final InMemoryMealPlanDataAccessObject mealPlanDataAccess;

    public AppBuilder() {
        foodDataAccess = new InMemoryFoodDataAccessObject();
        mealPlanDataAccess =
                new InMemoryMealPlanDataAccessObject(foodDataAccess);
    }

    public AddFoodView buildAddFoodView() {
        AddFoodViewModel viewModel = new AddFoodViewModel();
        AddFoodOutputBoundary presenter =
                new AddFoodPresenter(viewModel);
        AddFoodInputBoundary interactor =
                new AddFoodInteractor(foodDataAccess, presenter);
        AddFoodController controller =
                new AddFoodController(interactor);

        return new AddFoodView(controller, viewModel);
    }

    public FoodBankView buildFoodBankView() {
        ViewFoodBankViewModel viewModel =
                new ViewFoodBankViewModel();
        ViewFoodBankOutputBoundary presenter =
                new ViewFoodBankPresenter(viewModel);
        ViewFoodBankInputBoundary interactor =
                new ViewFoodBankInteractor(foodDataAccess, presenter);
        ViewFoodBankController controller =
                new ViewFoodBankController(interactor);

        return new FoodBankView(controller, viewModel);
    }

    public CreatePlanView buildCreatePlanView() {
        CreatePlanViewModel viewModel =
                new CreatePlanViewModel();
        CreatePlanOutputBoundary presenter =
                new CreatePlanPresenter(viewModel);
        CreatePlanInputBoundary interactor =
                new CreatePlanInteractor(
                        mealPlanDataAccess, presenter);
        CreatePlanController controller =
                new CreatePlanController(interactor);

        return new CreatePlanView(controller, viewModel);
    }

    public AddPlannedMealView buildAddPlannedMealView() {
        AddPlannedMealViewModel viewModel =
                new AddPlannedMealViewModel();
        AddPlannedMealOutputBoundary presenter =
                new AddPlannedMealPresenter(viewModel);
        AddPlannedMealInputBoundary interactor =
                new AddPlannedMealInteractor(
                        mealPlanDataAccess, presenter);
        AddPlannedMealController controller =
                new AddPlannedMealController(interactor);
        ChangePlannedPortionOutputBoundary changePresenter =
                new ChangePlannedPortionPresenter(viewModel);
        ChangePlannedPortionInputBoundary changeInteractor =
                new ChangePlannedPortionInteractor(
                        mealPlanDataAccess, changePresenter);
        ChangePlannedPortionController changeController =
                new ChangePlannedPortionController(changeInteractor);
        RemovePlannedPortionOutputBoundary removePresenter =
                new RemovePlannedPortionPresenter(viewModel);
        RemovePlannedPortionInputBoundary removeInteractor =
                new RemovePlannedPortionInteractor(
                        mealPlanDataAccess, removePresenter);
        RemovePlannedPortionController removeController =
                new RemovePlannedPortionController(removeInteractor);
        SwapPlannedMealsPresenter swapPresenter =
                new SwapPlannedMealsPresenter(viewModel);
        SwapPlannedMealsInputBoundary swapInteractor =
                new SwapPlannedMealsInteractor(
                        mealPlanDataAccess, swapPresenter);
        SwapPlannedMealsController swapController =
                new SwapPlannedMealsController(swapInteractor);

        return new AddPlannedMealView(
                controller, changeController, removeController,
                swapController, viewModel);
    }
}

