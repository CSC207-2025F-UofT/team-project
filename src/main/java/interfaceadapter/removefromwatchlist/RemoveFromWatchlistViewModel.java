package interfaceadapter.removefromwatchlist;

import interfaceadapter.ViewModel;

/** Stores the outcome of removing a stock from the watchlist. */
public class RemoveFromWatchlistViewModel extends ViewModel<RemoveFromWatchlistState> {
  /** Fired when a removal attempt finishes. */
  public static final String REMOVE_PROPERTY = "remove";

  /** Creates the view model before any removal has been attempted. */
  public RemoveFromWatchlistViewModel() {
    super("remove from watchlist");
    setState(new RemoveFromWatchlistState(null, null, null, false));
  }
}
