package usecase.watchlist;

/**
 * The stock to add to or remove from the watchlist.
 *
 * @param ticker the stock's ticker, as shown on screen
 */
public record WatchlistInputData(String ticker) {
}
