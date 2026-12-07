package use_case.undo;

/**
 * The input boundary for the Undo use case.
 */
public interface UndoInputBoundary {

    /**
     * Undoes the most recent action.
     */
    void execute();
}