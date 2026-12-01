package dataaccess;

import entity.PricePoint;
import entity.Quote;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import okhttp3.OkHttpClient;
import usecase.shared.StockDataUnavailableException;

/**
 * Gets daily price history and fallback quotes from Twelve Data.
 *
 * <p>The free plan allows 8 requests a minute and 800 a day, so callers should cache what this
 * returns. Twelve Data answers a problem with a matching HTTP status (400 for no data, 401 for a
 * bad key, 404 for an unknown ticker, 429 when out of credits) and a JSON error in the body.
 */
final class TwelveDataClient {

  /** Twelve Data's API address. */
  static final String BASE_URL = "https://api.twelvedata.com";

  /** The most days one {@code /time_series} request returns. */
  static final int MAX_POINTS = 5000;

  private final ApiClient api;

  /**
   * Creates a client that calls Twelve Data.
   *
   * @param http the shared HTTP client
   * @param key the Twelve Data API key
   */
  TwelveDataClient(OkHttpClient http, String key) {
    this(new ApiClient(http, "Twelve Data", BASE_URL, "Authorization", "apikey " + key));
  }

  /** Creates a client that sends its requests through {@code api}; for tests. */
  TwelveDataClient(ApiClient api) {
    this.api = Objects.requireNonNull(api, "api");
  }

  /**
   * Gets a stock's daily prices from {@code from} to {@code to}, both included.
   *
   * @param ticker the ticker symbol, in any case
   * @param from the first day to include
   * @param to the last day to include
   * @return one point per trading day, oldest first; empty if there were none, such as over a
   *     weekend
   * @throws IllegalArgumentException if {@code to} is before {@code from}
   * @throws StockDataUnavailableException if the request fails or Twelve Data doesn't know the
   *     ticker
   */
  List<PricePoint> dailyHistory(String ticker, LocalDate from, LocalDate to)
      throws StockDataUnavailableException {
    if (to.isBefore(from)) {
      throw new IllegalArgumentException("End date " + to + " is before start date " + from);
    }
    // Twelve Data leaves end_date's own day out, so ask for one day more
    String body;
    try {
      body = api.get("time_series", Map.of(
          "symbol", normalize(ticker),
          "interval", "1day",
          "start_date", from.toString(),
          "end_date", to.plusDays(1).toString(),
          "outputsize", String.valueOf(MAX_POINTS)));
    } catch (HttpStatusException e) {
      // Twelve Data answers HTTP 400 "No data is available" for a range with no trading days
      if (TwelveDataJson.isNoDataError(e.body())) {
        return List.of();
      }
      throw e;
    }
    if (TwelveDataJson.isNoDataError(body)) {
      return List.of();
    }
    List<PricePoint> inRange = new ArrayList<>();
    for (PricePoint point : TwelveDataJson.timeSeries(body)) {
      if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
        inRange.add(point);
      }
    }
    return List.copyOf(inRange);
  }

  /**
   * Gets a stock's latest quote. The app uses it only when Finnhub fails.
   *
   * @param ticker the ticker symbol, in any case
   * @return the quote
   * @throws StockDataUnavailableException if the request fails or Twelve Data doesn't know the
   *     ticker
   */
  Quote quote(String ticker) throws StockDataUnavailableException {
    return TwelveDataJson.quote(api.get("quote", Map.of("symbol", normalize(ticker))));
  }

  private static String normalize(String ticker) {
    return ticker.trim().toUpperCase(Locale.ROOT);
  }
}
