package interface_adapter.undo_edit;

/**
 * Something that wants to know when the Undo Edit state changes, such as the
 * edit screen that shows the undo result.
 */
public interface UndoEditViewModelListener {

    /**
     * The Undo Edit state was updated.
     */
    void stateChanged();
}

