package usecase.watchlist;

/**
 * Loads the logged-in user's watchlist with current prices. The price refresh calls it again
 * every minute.
 */
public interface ListWatchlistInputBoundary {

  /** Loads the watchlist. The outcome goes to the {@link WatchlistOutputBoundary}. */
  void execute();
}
