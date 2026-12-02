package usecase.comparetwostocks;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.NavigableMap;

/**
 * Data access interface for the Compare Two Stocks use case.
 */
public interface CompareTwoStocksDataAccessInterface {
  /**
   * Gets the daily closing prices of a stock over a past period. A stock with less history than
   * the period returns the prices it has, so the result may start later than the period does.
   *
   * @param ticker The ticker of the stock
   * @param historyLength How many years of history to return
   * @return The closing prices keyed by trading day, oldest first
   * @throws RuntimeException If the prices could not be retrieved
   */
  NavigableMap<LocalDate, Double> getDailyPrices(String ticker, int historyLength);

  /**
   * Gets the tickers of the stocks in the user's watchlist.
   *
   * @return The tickers in the watchlist
   * @throws IOException If the watchlist could not be read
   */
  List<String> getWatchlistTickers() throws IOException;
}
