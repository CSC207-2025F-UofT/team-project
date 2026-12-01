package interface_adapter.edit_saved_recipe;

import java.util.ArrayList;
import java.util.List;
import use_case.edit_saved_recipe.EditSavedRecipeOutputBoundary;
import use_case.edit_saved_recipe.EditSavedRecipeOutputData;
import use_case.edit_saved_recipe.IngredientData;

/**
 * The Presenter for the Edit Saved Recipe use case. Turns the interactor's
 * result into the edit form's state.
 */
public class EditSavedRecipePresenter implements EditSavedRecipeOutputBoundary {

    private final EditSavedRecipeViewModel editSavedRecipeViewModel;

    /**
     * Creates the presenter.
     *
     * @param editSavedRecipeViewModel the view model behind the edit form
     */
    public EditSavedRecipePresenter(EditSavedRecipeViewModel editSavedRecipeViewModel) {
        this.editSavedRecipeViewModel = editSavedRecipeViewModel;
    }

    /**
     * Fills the form with the recipe as saved and shows a success message.
     *
     * @param outputData the recipe as it is after the edit
     */
    @Override
    public void prepareSuccessView(EditSavedRecipeOutputData outputData) {
        final EditSavedRecipeState state = editSavedRecipeViewModel.getState();
        state.setApiId(outputData.getApiId());
        state.setNotes(outputData.getNotes());
        state.setServings(outputData.getServings());

        final List<String> names = new ArrayList<>();
        final List<String> measures = new ArrayList<>();
        for (IngredientData row : outputData.getIngredients()) {
            names.add(row.getName());
            measures.add(row.getMeasure());
        }
        state.setIngredientNames(names);
        state.setIngredientMeasures(measures);

        state.setSuccessMessage("Saved changes to " + outputData.getName() + ".");
        state.setErrorMessage(null);
        editSavedRecipeViewModel.notifyStateChanged();
    }

    /**
     * Shows why the edit was rejected. Leaves the form fields as they are, so
     * the user can fix them.
     *
     * @param errorMessage why the edit was rejected
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final EditSavedRecipeState state = editSavedRecipeViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        editSavedRecipeViewModel.notifyStateChanged();
    }
}
