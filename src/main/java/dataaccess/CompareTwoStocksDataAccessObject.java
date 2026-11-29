package dataaccess;

import entities.Stock;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import usecase.comparetwostocks.CompareTwoStocksDataAccessInterface;
import usecase.estimateroi.EstimateRoiDataAccessInterface;

/**
 * Supplies prices and the watchlist for the Compare Two Stocks use case.
 *
 * <p>Prices come from the Estimate ROI data access object, so prices fetched for an estimate are
 * reused for a comparison without another API request.
 */
public class CompareTwoStocksDataAccessObject implements CompareTwoStocksDataAccessInterface {
  private final EstimateRoiDataAccessInterface prices;
  private final FileWatchlistDataAccessObject watchlist;

  /**
   * Creates a data access object for the Compare Two Stocks use case.
   *
   * @param prices The source of historical prices (shared with the Estimate ROI use case)
   * @param watchlist The user's saved watchlist
   */
  public CompareTwoStocksDataAccessObject(EstimateRoiDataAccessInterface prices,
                                          FileWatchlistDataAccessObject watchlist) {
    this.prices = prices;
    this.watchlist = watchlist;
  }

  @Override
  public List<Double> getHistoricalPrices(String ticker, int historyLength) {
    return prices.getHistoricalPrices(ticker, historyLength);
  }

  @Override
  public List<String> getWatchlistTickers() throws IOException {
    final List<String> tickers = new ArrayList<>();
    for (Stock stock : watchlist.getWatchlistStocks()) {
      tickers.add(stock.getTicker());
    }
    return tickers;
  }
}
