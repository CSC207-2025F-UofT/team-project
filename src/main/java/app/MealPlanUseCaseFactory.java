package app;

import interface_adapter.meal_plan.AddMealToPlanController;
import interface_adapter.meal_plan.AddMealToPlanPresenter;
import interface_adapter.meal_plan.MealPlanRecipeOptionsPresenter;
import interface_adapter.meal_plan.MealPlanViewModel;
import interface_adapter.view_saved_recipes.ViewSavedRecipesController;
import interface_adapter.meal_plan.ViewMealPlanController;
import interface_adapter.meal_plan.ViewMealPlanPresenter;
import use_case.view_meal_plan.ViewMealPlanDataAccessInterface;
import use_case.view_meal_plan.ViewMealPlanInteractor;
import use_case.add_meal_to_plan.AddMealToPlanDataAccessInterface;
import use_case.add_meal_to_plan.AddMealToPlanInteractor;
import use_case.add_meal_to_plan.SavedRecipeLookup;
import use_case.view_saved_recipes.ViewSavedRecipesDataAccessInterface;
import use_case.view_saved_recipes.ViewSavedRecipesInteractor;
import view.MealPlanView;

/**
 * Builds the meal plan screen with the Add Meal to Plan use case wired in.
 * Keeping the wiring here means adding the screen to the app is a single call
 * from AppBuilder, so the shared app can include it without knowing its internals.
 */
public final class MealPlanUseCaseFactory {

    private MealPlanUseCaseFactory() {
    }

    /**
     * Creates the meal plan screen and the presenter, interactor and controller behind it.
     *
     * @param viewModel      the meal plan view model, shared by the presenter and the view
     * @param recipeLookup   where saved recipes are found
     * @param planDataAccess where the weekly plan is read and stored
     * @return the meal plan screen
     */
    public static MealPlanView create(MealPlanViewModel viewModel,
                                      SavedRecipeLookup recipeLookup,
                                      AddMealToPlanDataAccessInterface planDataAccess) {
        AddMealToPlanPresenter presenter = new AddMealToPlanPresenter(viewModel);
        AddMealToPlanInteractor interactor =
                new AddMealToPlanInteractor(recipeLookup, planDataAccess, presenter);
        AddMealToPlanController controller = new AddMealToPlanController(interactor);
        return new MealPlanView(viewModel, controller);
    }

    /**
     * Creates the controller that refreshes the meal plan's recipe drop-down. It
     * runs the View Saved Recipes use case with a presenter for the meal plan
     * screen, so the drop-down always lists what is saved right now.
     *
     * @param viewModel  the meal plan view model whose recipe options are updated
     * @param recipeList where the saved recipes are listed from
     * @return a controller; call {@code execute()} to refresh the drop-down
     */
    public static ViewSavedRecipesController createRecipeOptionsLoader(
            MealPlanViewModel viewModel, ViewSavedRecipesDataAccessInterface recipeList) {
        MealPlanRecipeOptionsPresenter presenter = new MealPlanRecipeOptionsPresenter(viewModel);
        ViewSavedRecipesInteractor interactor =
                new ViewSavedRecipesInteractor(recipeList, presenter);
        return new ViewSavedRecipesController(interactor);
    }
    /**
     * Creates the controller that shows the stored plan on the meal plan screen,
     * for example when the screen opens after the app restarts.
     *
     * @param viewModel      the meal plan view model to update
     * @param planDataAccess where the weekly plan is read from
     * @return a controller; call {@code execute()} to show the stored plan
     */
    public static ViewMealPlanController createPlanLoader(
            MealPlanViewModel viewModel, ViewMealPlanDataAccessInterface planDataAccess) {
        ViewMealPlanPresenter presenter = new ViewMealPlanPresenter(viewModel);
        return new ViewMealPlanController(new ViewMealPlanInteractor(planDataAccess, presenter));
    }
}

