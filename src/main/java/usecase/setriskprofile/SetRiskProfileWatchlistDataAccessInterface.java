package usecase.setriskprofile;

import entities.Stock;
import java.io.IOException;
import java.util.List;

/**
 * Data access interface for reading the stocks the user can estimate for, which are the stocks
 * in their watchlist.
 */
public interface SetRiskProfileWatchlistDataAccessInterface {
  /**
   * Loads the stocks in the user's watchlist.
   *
   * @return The saved stocks, or an empty list if no watchlist has been saved
   * @throws IOException If the watchlist cannot be read
   */
  List<Stock> getWatchlistStocks() throws IOException;
}
