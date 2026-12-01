package use_case.view_recipe_details;

/**
 * The input boundary for the View Recipe Details use case. The controller
 * calls this; the interactor implements it.
 */
public interface ViewRecipeDetailsInputBoundary {

    /**
     * Looks up one recipe's full details.
     *
     * @param inputData which recipe to show
     */
    void execute(ViewRecipeDetailsInputData inputData);
}
