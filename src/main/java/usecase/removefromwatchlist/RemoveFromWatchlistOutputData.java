package usecase.removefromwatchlist;

import java.util.List;

/**
 * The output data for a successful removal in the Remove From Watchlist Use Case.
 */
public class RemoveFromWatchlistOutputData {
  private final String removedTicker;
  private final List<String> watchlistTickers;

  /**
   * Creates the output data.
   *
   * @param removedTicker The normalized ticker that was removed
   * @param watchlistTickers Every ticker left in the watchlist after the removal
   */
  public RemoveFromWatchlistOutputData(String removedTicker, List<String> watchlistTickers) {
    this.removedTicker = removedTicker;
    this.watchlistTickers = List.copyOf(watchlistTickers);
  }

  public String getRemovedTicker() {
    return removedTicker;
  }

  public List<String> getWatchlistTickers() {
    return watchlistTickers;
  }
}
