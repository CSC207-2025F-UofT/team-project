package interface_adapter.generate_playlist;

/**
 * Listener notified whenever {@link GeneratePlaylistViewModel} state changes.
 */
public interface GeneratePlaylistViewModelListener {

    /**
     * Called when the view model updates its state.
     *
     * @param state the latest GeneratePlaylistState
     */
    void onGeneratePlaylistStateChanged(GeneratePlaylistState state);
}