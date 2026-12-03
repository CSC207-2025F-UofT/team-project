package dataaccess;

import entity.CompanyProfile;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * A stock data gateway that serves real responses recorded from Finnhub and Twelve Data, so
 * tests and the app can run without calling the real services. The recorded files are in
 * {@code src/main/resources/fake-stock-data/}; {@code spike/MarketDataSpike.java} re-records
 * them.
 *
 * <p>The recorded history stops at {@link #LAST_RECORDED_DAY}. Anything that works out dates
 * from today, such as the chart's 1M, 6M and 1Y ranges, must use a {@code Clock} fixed to that
 * day when running on this fake, including in fake data mode, or its results come back partly
 * or entirely empty.
 */
public class FakeStockDataGateway implements StockDataGateway {

  /** The tickers that have recorded data. */
  public static final List<String> TICKERS = List.of("AAPL", "MSFT", "GOOGL", "AMZN", "NVDA");

  /** The first day of recorded history. */
  public static final LocalDate FIRST_RECORDED_DAY = LocalDate.of(2025, 10, 20);

  /** The last day of recorded history, which is also the day the quotes are from. */
  public static final LocalDate LAST_RECORDED_DAY = LocalDate.of(2026, 10, 30);

  private static final String DATA_DIR = "/fake-stock-data/";

  private final Map<String, Quote> quotes = new HashMap<>();
  private final Map<String, CompanyProfile> profiles = new HashMap<>();
  private final Map<String, List<PricePoint>> histories = new HashMap<>();

  /**
   * Creates the gateway and loads the recorded data for every ticker in {@link #TICKERS}.
   *
   * @throws IllegalStateException if a recorded file is missing or can't be read
   */
  public FakeStockDataGateway() {
    for (String ticker : TICKERS) {
      try {
        quotes.put(ticker, FinnhubJson.quote(ticker, read(ticker + "-quote.json")));
        profiles.put(ticker, FinnhubJson.profile(read(ticker + "-profile.json")));
        histories.put(ticker, TwelveDataJson.timeSeries(read(ticker + "-history.json")));
      } catch (StockDataUnavailableException e) {
        throw new IllegalStateException("Can't read the recorded data for " + ticker, e);
      }
    }
  }

  /**
   * {@inheritDoc}
   *
   * <p>Searches only the recorded tickers, ignoring case. An exact ticker comes first, then
   * tickers starting with the query, then companies whose name contains it. A blank query
   * matches nothing.
   */
  @Override
  public List<Stock> search(String query) throws StockDataUnavailableException {
    String wanted = query.trim().toUpperCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return List.of();
    }
    List<Stock> exactTicker = new ArrayList<>();
    List<Stock> tickerStart = new ArrayList<>();
    List<Stock> nameContains = new ArrayList<>();
    for (String ticker : TICKERS) {
      Stock stock = profiles.get(ticker).stock();
      if (ticker.equals(wanted)) {
        exactTicker.add(stock);
      } else if (ticker.startsWith(wanted)) {
        tickerStart.add(stock);
      } else if (stock.name().toUpperCase(Locale.ROOT).contains(wanted)) {
        nameContains.add(stock);
      }
    }
    List<Stock> results = new ArrayList<>(exactTicker);
    results.addAll(tickerStart);
    results.addAll(nameContains);
    return List.copyOf(results);
  }

  @Override
  public Quote getQuote(String ticker) throws StockDataUnavailableException {
    Quote quote = quotes.get(ticker);
    if (quote == null) {
      throw new StockDataUnavailableException("No quote for ticker: " + ticker);
    }
    return quote;
  }

  @Override
  public CompanyProfile getProfile(String ticker) throws StockDataUnavailableException {
    CompanyProfile profile = profiles.get(ticker);
    if (profile == null) {
      throw new StockDataUnavailableException("No profile for ticker: " + ticker);
    }
    return profile;
  }

  /**
   * {@inheritDoc}
   *
   * <p>The recorded history covers {@link #FIRST_RECORDED_DAY} to {@link #LAST_RECORDED_DAY},
   * so days outside that range are missing from the result.
   *
   * @throws IllegalArgumentException if {@code to} is before {@code from}
   */
  @Override
  public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to)
      throws StockDataUnavailableException {
    if (to.isBefore(from)) {
      throw new IllegalArgumentException("End date " + to + " is before start date " + from);
    }
    List<PricePoint> history = histories.get(ticker);
    if (history == null) {
      throw new StockDataUnavailableException("No history for ticker: " + ticker);
    }
    List<PricePoint> inRange = new ArrayList<>();
    for (PricePoint point : history) {
      if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
        inRange.add(point);
      }
    }
    return List.copyOf(inRange);
  }

  private static String read(String fileName) {
    try (InputStream in = FakeStockDataGateway.class.getResourceAsStream(DATA_DIR + fileName)) {
      if (in == null) {
        throw new IllegalStateException("Missing recorded file: " + DATA_DIR + fileName);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Can't read recorded file: " + DATA_DIR + fileName, e);
    }
  }

  /**
   * Picks out the price points that fall between two dates.
   *
   * @param from the first day to include
   * @param to the last day to include
   * @param history the price points to pick from
   * @return the points dated from {@code from} to {@code to}, both included, in the order they
   *     appear in {@code history}; never null, and cannot be modified
   */
  public static List<PricePoint> getPricePoints(LocalDate from, LocalDate to, List<PricePoint> history) {
    List<PricePoint> inRange = new ArrayList<>();
    for (PricePoint point : history) {
      if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
        inRange.add(point);
      }
    }
    return List.copyOf(inRange);
  }
}
