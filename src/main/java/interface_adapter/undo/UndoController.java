package interface_adapter.undo;

import use_case.undo.UndoInputBoundary;

/**
 * Controller for the Undo use case.
 */
public class UndoController {

    private final UndoInputBoundary undoInteractor;

    public UndoController(UndoInputBoundary undoInteractor) {
        this.undoInteractor = undoInteractor;
    }

    /**
     * Undoes the most recent action.
     */
    public void execute() {
        undoInteractor.execute();
    }
}