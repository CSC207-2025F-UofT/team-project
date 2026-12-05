package interface_adapters.load.game_list;

import java.util.ArrayList;

/**
 * View Model for the game lists, holding the presentation state and managing the listener notification
 */
public class GamesListViewModel {
    private final ArrayList<GamesListViewModelListener> listeners = new ArrayList<>();

    private GamesListState state =  new GamesListState();

    /**
     * Registers a listener to be notified
     * @param listener listener to add
     */
    public void addListener (GamesListViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Returns the state of presentation
     * @return the state of presentation
     */
    public GamesListState getState() {return this.state;}

    /**
     * Replaces the state of presentation
     * @param state the new state of presentation
     */
    public void setState(GamesListState state) {this.state = state;}

    /**
     * Notifies all listeners that the state changed
     */
    public void notifyStateChanged() {
        for (GamesListViewModelListener listener : listeners){
            listener.gameListChanged();
        }
    }
}
