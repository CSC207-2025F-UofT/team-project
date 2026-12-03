package dataaccess;

import entity.CompanyProfile;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * A {@link StockDataGateway} that keeps another gateway's answers in memory for a while, so
 * repeated requests don't spend the data services' rate limits (Finnhub allows 60 calls a
 * minute, Twelve Data 8; see the README).
 *
 * <p>Quotes are kept for {@link #QUOTE_TIME_TO_LIVE}, because prices move. Company profiles and
 * price histories are kept for {@link #DAILY_TIME_TO_LIVE}, because they change at most once a
 * day. Searches aren't cached. Once an answer expires, the next request for it asks the wrapped
 * gateway again. Failures are never kept, so a request after a failure always tries again.
 *
 * <p>Safe to use from several threads: search runs on the Swing event thread and stock detail on
 * a background one. Two threads that miss at the same moment may both ask the wrapped gateway;
 * the later answer is the one kept.
 */
public class InMemoryStockDataGateway implements StockDataGateway {

  /** How long a quote is kept. */
  public static final Duration QUOTE_TIME_TO_LIVE = Duration.ofSeconds(60);

  /** How long a company profile or price history is kept. */
  public static final Duration DAILY_TIME_TO_LIVE = Duration.ofHours(24);

  /** Where answers come from when they aren't cached or have expired. */
  private final StockDataGateway source;

  /** Tells the time, so tests can move it forward instead of waiting. */
  private final Clock clock;

  /** Cached quotes, by ticker. */
  private final Map<String, CacheEntry<Quote>> quotes = new ConcurrentHashMap<>();

  /** Cached company profiles, by ticker. */
  private final Map<String, CacheEntry<CompanyProfile>> profiles = new ConcurrentHashMap<>();

  /** Cached price histories, by ticker and date range. */
  private final Map<HistoryKey, CacheEntry<List<PricePoint>>> histories =
      new ConcurrentHashMap<>();

  /**
   * Creates a cache in front of another gateway.
   *
   * @param source the gateway to ask when an answer isn't cached or has expired
   * @param clock tells the time
   * @throws NullPointerException if either argument is null
   */
  public InMemoryStockDataGateway(StockDataGateway source, Clock clock) {
    this.source = Objects.requireNonNull(source, "source");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * Searches the wrapped gateway. Searches aren't cached.
   *
   * @param query what the user typed
   * @return the wrapped gateway's results
   * @throws StockDataUnavailableException if the wrapped gateway fails
   */
  @Override
  public List<Stock> search(String query) throws StockDataUnavailableException {
    return source.search(query);
  }

  /**
   * Gets a stock's quote, from the cache if it was fetched in the last {@link
   * #QUOTE_TIME_TO_LIVE}.
   *
   * @param ticker the ticker symbol
   * @return the quote
   * @throws StockDataUnavailableException if it isn't cached and the wrapped gateway fails
   */
  @Override
  public Quote getQuote(String ticker) throws StockDataUnavailableException {
    return cached(quotes, ticker, QUOTE_TIME_TO_LIVE, () -> source.getQuote(ticker));
  }

  /**
   * Gets a company's profile, from the cache if it was fetched in the last {@link
   * #DAILY_TIME_TO_LIVE}.
   *
   * @param ticker the ticker symbol
   * @return the profile
   * @throws StockDataUnavailableException if it isn't cached and the wrapped gateway fails
   */
  @Override
  public CompanyProfile getProfile(String ticker) throws StockDataUnavailableException {
    return cached(profiles, ticker, DAILY_TIME_TO_LIVE, () -> source.getProfile(ticker));
  }

  /**
   * Gets a stock's daily prices between two dates, from the cache if the same range was fetched
   * in the last {@link #DAILY_TIME_TO_LIVE}.
   *
   * @param ticker the ticker symbol
   * @param from the first day to include
   * @param to the last day to include
   * @return the price points
   * @throws StockDataUnavailableException if it isn't cached and the wrapped gateway fails
   */
  @Override
  public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to)
      throws StockDataUnavailableException {
    return cached(
        histories,
        new HistoryKey(ticker, from, to),
        DAILY_TIME_TO_LIVE,
        () -> source.getDailyHistory(ticker, from, to));
  }

  /**
   * Returns the cached answer for a key if it hasn't expired, or else asks the wrapped gateway
   * and caches what it returns.
   *
   * @param cache the cache for this kind of answer
   * @param key what was asked for
   * @param timeToLive how long a new answer is kept
   * @param fetch asks the wrapped gateway
   * @return the answer
   * @throws StockDataUnavailableException if the wrapped gateway fails; nothing is cached then
   */
  private <K, V> V cached(Map<K, CacheEntry<V>> cache, K key, Duration timeToLive, Fetch<V> fetch)
      throws StockDataUnavailableException {
    // ConcurrentHashMap can't hold a null key, so let the wrapped gateway decide what null means.
    if (key == null) {
      return fetch.get();
    }
    Instant now = clock.instant();
    CacheEntry<V> entry = cache.get(key);
    if (entry != null && !entry.isExpired(now)) {
      return entry.value();
    }
    V value = fetch.get();
    if (value != null) {
      cache.put(key, new CacheEntry<>(value, now.plus(timeToLive)));
    }
    return value;
  }

  /**
   * A cached answer and when it stops being used.
   *
   * @param value the answer
   * @param expiresAt the moment it expires
   */
  private record CacheEntry<V>(V value, Instant expiresAt) {

    boolean isExpired(Instant now) {
      return !now.isBefore(expiresAt);
    }
  }

  /** What a price history request asked for; the same ticker can be asked for several ranges. */
  private record HistoryKey(String ticker, LocalDate from, LocalDate to) {}

  /** A call to the wrapped gateway. */
  @FunctionalInterface
  private interface Fetch<V> {
    V get() throws StockDataUnavailableException;
  }
}
