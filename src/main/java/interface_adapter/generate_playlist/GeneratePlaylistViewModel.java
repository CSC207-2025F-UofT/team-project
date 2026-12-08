package interface_adapter.generate_playlist;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observable ViewModel for the Generate Personalized Playlist view.
 */
public class GeneratePlaylistViewModel {

    public static final String VIEW_NAME = "generate_playlist";

    private final List<GeneratePlaylistViewModelListener> listeners =
            new CopyOnWriteArrayList<>();
    private GeneratePlaylistState state = new GeneratePlaylistState();

    public GeneratePlaylistState getState() {
        return new GeneratePlaylistState(state);
    }

    public void setState(GeneratePlaylistState state) {
        this.state = new GeneratePlaylistState(state);
    }

    public void addListener(GeneratePlaylistViewModelListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(GeneratePlaylistViewModelListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifies all registered listeners with a snapshot of the current state.
     */
    public void fireStateChanged() {
        final GeneratePlaylistState snapshot = getState();
        for (GeneratePlaylistViewModelListener listener : listeners) {
            listener.onGeneratePlaylistStateChanged(snapshot);
        }
    }

    /**
     * Resets the view model back to an empty state (useful on logout).
     */
    public void clear() {
        this.state = new GeneratePlaylistState();
        fireStateChanged();
    }
}