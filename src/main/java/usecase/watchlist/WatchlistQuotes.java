package usecase.watchlist;

import entity.Quote;
import entity.Watchlist;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/** Asks the stock data gateway for the current price of each stock on a watchlist. */
public class WatchlistQuotes {

  private final StockDataGateway stockData;

  /**
   * Creates the lookup.
   *
   * @param stockData where prices come from
   * @throws NullPointerException if {@code stockData} is null
   */
  public WatchlistQuotes(StockDataGateway stockData) {
    this.stockData = Objects.requireNonNull(stockData, "stockData");
  }

  /**
   * Returns each stock on the list with its current price, in the list's order. A stock whose
   * price can't be fetched is still returned, without a price.
   *
   * @param watchlist the stocks to price
   * @return one item per stock
   */
  public List<WatchlistItem> fetch(Watchlist watchlist) {
    List<WatchlistItem> items = new ArrayList<>();
    for (String ticker : watchlist.tickers()) {
      try {
        Quote quote = stockData.getQuote(ticker);
        items.add(new WatchlistItem(ticker, quote.price(), quote.change(), quote.changePercent()));
      } catch (StockDataUnavailableException e) {
        items.add(new WatchlistItem(ticker, null, null, null));
      }
    }
    return items;
  }
}
