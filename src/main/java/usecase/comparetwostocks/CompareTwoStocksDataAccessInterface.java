package usecase.comparetwostocks;

import java.io.IOException;
import java.util.List;

/**
 * Data access interface for the Compare Two Stocks use case.
 */
public interface CompareTwoStocksDataAccessInterface {
  /**
   * Gets the daily closing prices of a stock over a past period.
   *
   * @param ticker The ticker of the stock
   * @param historyLength How many years of history to return
   * @return The closing prices ordered from oldest to newest, or an empty list if the stock does
   *     not have the full period of history
   * @throws RuntimeException If the prices could not be retrieved
   */
  List<Double> getHistoricalPrices(String ticker, int historyLength);

  /**
   * Gets the tickers of the stocks in the user's watchlist.
   *
   * @return The tickers in the watchlist
   * @throws IOException If the watchlist could not be read
   */
  List<String> getWatchlistTickers() throws IOException;
}
