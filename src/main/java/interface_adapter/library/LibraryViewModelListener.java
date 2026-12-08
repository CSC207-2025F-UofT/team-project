package interface_adapter.library;

/**
 * Listener notified whenever {@link LibraryViewModel} state changes.
 */
public interface LibraryViewModelListener {

    /**
     * Called when the library state has been updated.
     *
     * @param state the latest library state
     */
    void onLibraryStateChanged(LibraryState state);
}