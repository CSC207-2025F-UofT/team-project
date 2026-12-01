package use_case.undo_edit;

/**
 * The input boundary for the Undo Edit use case.
 */
public interface UndoEditInputBoundary {

    /**
     * Undoes the last edit to a saved recipe.
     *
     * @param inputData which recipe to undo
     */
    void execute(UndoEditInputData inputData);
}