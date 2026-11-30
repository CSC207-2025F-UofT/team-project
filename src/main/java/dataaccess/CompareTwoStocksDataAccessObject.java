package dataaccess;

import entities.DailyAggregate;
import entities.Stock;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import usecase.comparetwostocks.CompareTwoStocksDataAccessInterface;

/**
 * Supplies prices and the watchlist for the Compare Two Stocks use case.
 *
 * <p>Prices are remembered for the rest of the day, so comparing the same stocks again does not
 * use another API request. This matters because the free API plan only allows a few requests per
 * minute.
 */
public class CompareTwoStocksDataAccessObject implements CompareTwoStocksDataAccessInterface {
  private final ApiStockDataAccessObject api;
  private final FileWatchlistDataAccessObject watchlist;
  private final Map<String, NavigableMap<LocalDate, Double>> cache = new HashMap<>();

  /**
   * Creates a data access object for the Compare Two Stocks use case.
   *
   * @param api The stock data API used to fetch daily aggregates
   * @param watchlist The user's saved watchlist
   */
  public CompareTwoStocksDataAccessObject(ApiStockDataAccessObject api,
                                          FileWatchlistDataAccessObject watchlist) {
    this.api = api;
    this.watchlist = watchlist;
  }

  /**
   * {@inheritDoc}
   *
   * @throws IllegalStateException If the API returns no data at all, which happens when the
   *     request fails (for example, when the API's rate limit is reached)
   */
  @Override
  public synchronized NavigableMap<LocalDate, Double> getDailyPrices(String ticker,
                                                                     int historyLength) {
    final LocalDate to = LocalDate.now().minusDays(1);
    final String key = ticker.toUpperCase(Locale.ROOT) + ":" + historyLength + ":" + to;
    final NavigableMap<LocalDate, Double> cached = cache.get(key);
    if (cached != null) {
      return cached;
    }

    final List<DailyAggregate> days =
            api.getDailyAggregates(new Stock(ticker), to.minusYears(historyLength), to);
    if (days.isEmpty()) {
      // A listed stock always has some trading days, so an empty answer means the request
      // failed. The API returns an empty result instead of an error when it is rate limited.
      throw new IllegalStateException("No price data returned for " + ticker);
    }

    final NavigableMap<LocalDate, Double> prices = new TreeMap<>();
    for (DailyAggregate day : days) {
      prices.put(LocalDate.ofInstant(day.getTime(), ZoneOffset.UTC), day.getClose());
    }
    final NavigableMap<LocalDate, Double> result = Collections.unmodifiableNavigableMap(prices);
    cache.put(key, result);
    return result;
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
