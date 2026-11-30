package usecase.removefromwatchlist;

/**
 * The input data for the Remove From Watchlist Use Case.
 */
public class RemoveFromWatchlistInputData {
  private final String ticker;

  /**
   * Creates the input data.
   *
   * @param ticker The ticker symbol of the watchlist stock the user chose to remove
   */
  public RemoveFromWatchlistInputData(String ticker) {
    this.ticker = ticker;
  }

  String getTicker() {
    return ticker;
  }
}
