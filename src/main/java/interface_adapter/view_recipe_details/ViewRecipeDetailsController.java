package interface_adapter.view_recipe_details;

import use_case.view_recipe_details.ViewRecipeDetailsInputBoundary;
import use_case.view_recipe_details.ViewRecipeDetailsInputData;

/**
 * The controller for the View Recipe Details use case. Turns the apiId the
 * view gives it into input data for the interactor.
 */
public class ViewRecipeDetailsController {

    private final ViewRecipeDetailsInputBoundary viewRecipeDetailsInteractor;

    /**
     * Creates the controller.
     *
     * @param viewRecipeDetailsInteractor the use case to call
     */
    public ViewRecipeDetailsController(ViewRecipeDetailsInputBoundary viewRecipeDetailsInteractor) {
        this.viewRecipeDetailsInteractor = viewRecipeDetailsInteractor;
    }

    /**
     * Asks the use case for one recipe's details.
     *
     * @param apiId the TheMealDB id of the recipe
     */
    public void execute(String apiId) {
        final ViewRecipeDetailsInputData inputData = new ViewRecipeDetailsInputData(apiId);
        viewRecipeDetailsInteractor.execute(inputData);
    }
}
