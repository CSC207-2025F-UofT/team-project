package interface_adapter.undo_edit;

import use_case.undo_edit.UndoEditInputBoundary;
import use_case.undo_edit.UndoEditInputData;

/**
 * The controller for the Undo Edit use case. Turns "undo my last change to
 * this recipe" from the edit screen into a call on the input boundary.
 */
public class UndoEditController {

    private final UndoEditInputBoundary undoEditInteractor;

    /**
     * Creates the controller.
     *
     * @param undoEditInteractor the Undo Edit use case
     */
    public UndoEditController(UndoEditInputBoundary undoEditInteractor) {
        this.undoEditInteractor = undoEditInteractor;
    }

    /**
     * Undoes the last edit to a saved recipe.
     *
     * @param apiId the TheMealDB id of the recipe on the edit screen
     */
    public void execute(String apiId) {
        undoEditInteractor.execute(new UndoEditInputData(apiId));
    }
}
