package use_case.undo;

public interface Command {
    /**
     * Does the action.
     */
    void execute();

    /**
     * Undoes the action.
     */
    void undo();
}
