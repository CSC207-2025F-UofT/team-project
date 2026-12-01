package use_case.edit_saved_recipe;

/**
 * The input boundary for the Edit Saved Recipe use case. The controller calls
 * this; the interactor implements it.
 */
public interface EditSavedRecipeInputBoundary {

    /**
     * Applies the whole edit form to a saved recipe, then saves it.
     *
     * @param inputData the edit form
     */
    void execute(EditSavedRecipeInputData inputData);
}
