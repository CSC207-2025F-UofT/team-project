package interfaceadapter.removefromwatchlist;

import java.util.List;

/** The outcome of the latest removal attempt, as shown by the watchlist view. */
public class RemoveFromWatchlistState {
  private final String removedTicker;
  private final List<String> watchlistTickers;
  private final String message;
  private final boolean error;

  RemoveFromWatchlistState(String removedTicker, List<String> watchlistTickers, String message,
                           boolean error) {
    this.removedTicker = removedTicker;
    this.watchlistTickers = watchlistTickers == null ? null : List.copyOf(watchlistTickers);
    this.message = message;
    this.error = error;
  }

  /**
   * Returns the ticker that was removed.
   *
   * @return The removed ticker, or null if the removal failed
   */
  public String getRemovedTicker() {
    return removedTicker;
  }

  /**
   * Returns the watchlist after the removal.
   *
   * @return The remaining tickers, or null if the removal failed and the watchlist is unchanged
   */
  public List<String> getWatchlistTickers() {
    return watchlistTickers;
  }

  public String getMessage() {
    return message;
  }

  public boolean isError() {
    return error;
  }
}
