package use_case.edit_saved_recipe;

/**
 * The output boundary for the Edit Saved Recipe use case. The interactor calls
 * this; the presenter implements it.
 */
public interface EditSavedRecipeOutputBoundary {

    /**
     * Prepares the view after the recipe was edited and saved.
     *
     * @param outputData the recipe as it is after the edit
     */
    void prepareSuccessView(EditSavedRecipeOutputData outputData);

    /**
     * Prepares the view after the edit was rejected. The recipe is unchanged.
     *
     * @param errorMessage why the edit was rejected
     */
    void prepareFailView(String errorMessage);
}
