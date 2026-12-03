package interface_adapter.ManageWatchlist;

import java.util.ArrayList;
import java.util.List;

public class ManageWatchlistViewModel {
    private final List<ManageWatchlistViewModelListener> listeners = new ArrayList<>();
    private ManageWatchlistState state = new ManageWatchlistState();

    public ManageWatchlistState getState() {
        return state;
    }

    public void setState(ManageWatchlistState state) {
        this.state = state;
    }

    /**
     * Registers a view that wants to be notified when the state changes.
     * @param listener the view
     */
    public void addListener(ManageWatchlistViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered views that the state changed.
     */
    public void fireStateChanged() {
        for (ManageWatchlistViewModelListener listener : listeners) {
            listener.onManageWatchlistStateChanged(state);
        }
    }
}
