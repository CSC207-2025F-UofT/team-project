package usecase.addtowatchlist;

import java.util.List;

/**
 * The output data for a successful search in the Add To Watchlist Use Case.
 */
public class AddToWatchlistSearchOutputData {
  private final String query;
  private final List<StockSearchResult> results;
  private final List<String> watchlistTickers;

  /**
   * Creates the output data.
   *
   * @param query The trimmed text that was searched for
   * @param results The matching stocks, best match first; never empty
   * @param watchlistTickers The tickers currently in the watchlist, or an empty list if the
   *     watchlist could not be read
   */
  public AddToWatchlistSearchOutputData(String query, List<StockSearchResult> results,
                                        List<String> watchlistTickers) {
    this.query = query;
    this.results = List.copyOf(results);
    this.watchlistTickers = List.copyOf(watchlistTickers);
  }

  public List<String> getWatchlistTickers() {
    return watchlistTickers;
  }

  public String getQuery() {
    return query;
  }

  public List<StockSearchResult> getResults() {
    return results;
  }
}
