package use_case.view_recipe_details;

/**
 * The output boundary for the View Recipe Details use case. The interactor
 * calls this; the presenter implements it.
 */
public interface ViewRecipeDetailsOutputBoundary {

    /**
     * Prepares the view to show the recipe's details.
     *
     * @param outputData the recipe's details
     */
    void prepareSuccessView(ViewRecipeDetailsOutputData outputData);

    /**
     * Prepares the view after the details could not be loaded.
     *
     * @param errorMessage why the details could not be loaded
     */
    void prepareFailView(String errorMessage);
}
