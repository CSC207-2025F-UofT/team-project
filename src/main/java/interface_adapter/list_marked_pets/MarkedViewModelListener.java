package interface_adapter.list_marked_pets;

/**
 * Told when the marked cats changed.
 */
public interface MarkedViewModelListener {
    /**
     * The state was updated.
     */
    void stateChanged();
}
