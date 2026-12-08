package interface_adapter.library;

import java.util.ArrayList;
import java.util.List;

/**
 * Observable ViewModel for the Library sidebar.
 */
public class LibraryViewModel {

    private final List<LibraryViewModelListener> listeners = new ArrayList<>();
    private LibraryState state = new LibraryState();

    public LibraryState getState() {
        return state;
    }

    public void setState(LibraryState state) {
        this.state = state;
    }

    /**
     * Resets the library state to empty (for example, on logout).
     */
    public void clear() {
        this.state = new LibraryState();
        notifyStateChanged();
    }

    public void addListener(LibraryViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LibraryViewModelListener listener : listeners) {
            listener.onLibraryStateChanged(state);
        }
    }
}