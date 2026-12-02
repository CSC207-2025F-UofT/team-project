package dataaccess;

import entities.DailyAggregate;
import entities.Stock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import usecase.estimateroi.EstimateRoiDataAccessInterface;

/**
 * Supplies closing prices for the Estimate ROI use case from the stock data API.
 *
 * <p>Results are remembered for the rest of the day, so asking for the same stock and history
 * length again does not use another API request. This matters because the free API plan only
 * allows a few requests per minute. Estimates run on background threads, so the cache is only
 * used by one thread at a time.
 */
public class EstimateRoiDataAccessObject implements EstimateRoiDataAccessInterface {
  /** How long after the requested start date the first data point may be (weekends, holidays). */
  private static final int START_TOLERANCE_DAYS = 14;

  private final ApiStockDataAccessObject api;
  private final Map<String, List<Double>> cache = new HashMap<>();

  /**
   * Creates a data access object for the Estimate ROI use case.
   *
   * @param api The stock data API used to fetch daily aggregates
   */
  public EstimateRoiDataAccessObject(ApiStockDataAccessObject api) {
    this.api = api;
  }

  /**
   * {@inheritDoc}
   *
   * @throws IllegalStateException If the API returns no data at all, which happens when the
   *     request fails (for example, when the API's rate limit is reached)
   */
  @Override
  public synchronized List<Double> getHistoricalPrices(String ticker, int historyLength) {
    final LocalDate to = LocalDate.now().minusDays(1);
    final String key = ticker.toUpperCase(Locale.ROOT) + ":" + historyLength + ":" + to;
    final List<Double> cached = cache.get(key);
    if (cached != null) {
      return cached;
    }

    final LocalDate from = to.minusYears(historyLength);
    final List<DailyAggregate> days =
            new ArrayList<>(api.getDailyAggregates(new Stock(ticker), from, to));
    if (days.isEmpty()) {
      // A listed stock always has some trading days, so an empty answer means the request
      // failed. The API returns an empty result instead of an error when it is rate limited.
      throw new IllegalStateException("No price data returned for " + ticker);
    }
    days.sort(Comparator.comparing(DailyAggregate::getTime));

    final List<Double> prices = new ArrayList<>();
    // If the first data point is well after the requested start, the stock does not have the
    // full period of history, so an empty list is returned.
    final Instant latestAcceptableStart =
            from.plusDays(START_TOLERANCE_DAYS).atStartOfDay().toInstant(ZoneOffset.UTC);
    if (!days.get(0).getTime().isAfter(latestAcceptableStart)) {
      for (DailyAggregate day : days) {
        prices.add(day.getClose());
      }
    }

    final List<Double> result = List.copyOf(prices);
    cache.put(key, result);
    return result;
  }
}
