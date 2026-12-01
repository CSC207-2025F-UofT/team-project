package interface_adapter.undo_edit;

import interface_adapter.edit_saved_recipe.EditSavedRecipeState;
import interface_adapter.edit_saved_recipe.EditSavedRecipeViewModel;
import use_case.undo_edit.UndoEditOutputBoundary;
import use_case.undo_edit.UndoEditOutputData;

/**
 * The presenter for the Undo Edit use case. On success it puts the restored
 * values back into the edit form and reports the undo; otherwise it reports
 * why nothing was undone and leaves the form as it is. It only ever sees
 * output data, never a Recipe.
 */
public class UndoEditPresenter implements UndoEditOutputBoundary {

    private final EditSavedRecipeViewModel editSavedRecipeViewModel;
    private final UndoEditViewModel undoEditViewModel;

    /**
     * Creates the presenter.
     *
     * @param editSavedRecipeViewModel the view model behind the edit form
     * @param undoEditViewModel        the view model that holds the undo result message
     */
    public UndoEditPresenter(EditSavedRecipeViewModel editSavedRecipeViewModel,
                             UndoEditViewModel undoEditViewModel) {
        this.editSavedRecipeViewModel = editSavedRecipeViewModel;
        this.undoEditViewModel = undoEditViewModel;
    }

    /**
     * Fills the edit form with the recipe as it was before the last edit, then
     * shows a success message.
     *
     * @param outputData the recipe after the undo
     */
    @Override
    public void prepareSuccessView(UndoEditOutputData outputData) {
        final EditSavedRecipeState form = editSavedRecipeViewModel.getState();
        form.setApiId(outputData.getApiId());
        form.setRecipeName(outputData.getName());
        form.setNotes(outputData.getNotes());
        form.setServings(outputData.getServings());
        form.setIngredientNames(outputData.getIngredientNames());
        form.setIngredientMeasures(outputData.getIngredientMeasures());
        form.setSuccessMessage(null);
        form.setErrorMessage(null);
        editSavedRecipeViewModel.notifyStateChanged();

        final UndoEditState undoState = undoEditViewModel.getState();
        undoState.setSuccessMessage("Undid your last change to " + outputData.getName() + ".");
        undoState.setErrorMessage(null);
        undoEditViewModel.notifyStateChanged();
    }

    /**
     * Shows why nothing was undone. The form keeps what it shows.
     *
     * @param errorMessage why nothing was undone
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final UndoEditState undoState = undoEditViewModel.getState();
        undoState.setErrorMessage(errorMessage);
        undoState.setSuccessMessage(null);
        undoEditViewModel.notifyStateChanged();
    }
}
