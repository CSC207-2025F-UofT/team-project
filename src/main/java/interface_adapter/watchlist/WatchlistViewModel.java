package interface_adapter.watchlist;

import java.util.ArrayList;
import java.util.List;

/**
 * View model holding {@link WatchlistState} and notifying registered view listeners of changes.
 */
public class WatchlistViewModel {

  public static final String TITLE_LABEL = "Movie Diary - Watchlist";
  public static final String VIEW_NAME = "watchlist";

  private final List<WatchlistViewModelListener> listeners = new ArrayList<>();

  private WatchlistState state = new WatchlistState();

  public WatchlistState getState() {
    return this.state;
  }

  public void setState(WatchlistState state) {
    this.state = state;
  }

  /**
   * Registers a listener to be notified when the watchlist state changes.
   *
   * @param listener the listener to register
   */
  public void addListener(WatchlistViewModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Notifies all registered listeners that the watchlist state has been updated.
   */
  public void notifyStateChanged() {
    for (WatchlistViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
