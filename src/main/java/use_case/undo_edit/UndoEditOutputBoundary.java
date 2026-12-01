package use_case.undo_edit;

/**
 * The output boundary for the Undo Edit use case.
 */
public interface UndoEditOutputBoundary {

    /**
     * Shows the recipe as it is after the undo.
     *
     * @param outputData the recipe after the undo
     */
    void prepareSuccessView(UndoEditOutputData outputData);

    /**
     * Shows why nothing was undone.
     *
     * @param errorMessage a message for the user
     */
    void prepareFailView(String errorMessage);
}
