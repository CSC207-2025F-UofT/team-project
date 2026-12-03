package dataaccess;

import entity.CompanyProfile;
import entity.Quote;
import entity.Stock;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import okhttp3.OkHttpClient;
import usecase.shared.StockDataUnavailableException;

/**
 * Gets quotes, company profiles and symbol search from Finnhub. Daily history isn't on Finnhub's
 * free plan, so the app's gateway gets that from Twelve Data instead.
 *
 * <p>Finnhub's {@code /search} doesn't say where each result trades, so search looks the exchange
 * up in Finnhub's list of every US symbol. The list is about 7 MB, so it is fetched at most once a
 * day and saved to a cache file; results not in it are foreign listings and are dropped.
 */
final class FinnhubClient {

  /** Finnhub's API address. */
  static final String BASE_URL = "https://finnhub.io/api/v1";

  /** How long the US symbol list is used before it is fetched again. */
  static final Duration SYMBOL_LIST_MAX_AGE = Duration.ofDays(1);

  private static final String KEY_HEADER = "X-Finnhub-Token";
  private static final String CACHE_HEADER = "# fetched ";

  private final ApiClient api;
  private final Clock clock;
  private final Path symbolCache;

  private Map<String, String> exchanges;
  private Instant exchangesFetched;

  /**
   * Creates a client that calls Finnhub.
   *
   * @param http the shared HTTP client
   * @param key the Finnhub API key
   * @param clock tells when the symbol list is a day old
   * @param symbolCache where to save the US symbol list between runs
   */
  FinnhubClient(OkHttpClient http, String key, Clock clock, Path symbolCache) {
    this(new ApiClient(http, "Finnhub", BASE_URL, KEY_HEADER, key), clock, symbolCache);
  }

  /** Creates a client that sends its requests through {@code api}; for tests. */
  FinnhubClient(ApiClient api, Clock clock, Path symbolCache) {
    this.api = Objects.requireNonNull(api, "api");
    this.clock = Objects.requireNonNull(clock, "clock");
    this.symbolCache = Objects.requireNonNull(symbolCache, "symbolCache");
  }

  /**
   * Gets a stock's latest quote.
   *
   * @param ticker the ticker symbol, in any case
   * @return the quote
   * @throws StockDataUnavailableException if the request fails or Finnhub doesn't know the ticker
   */
  Quote quote(String ticker) throws StockDataUnavailableException {
    String symbol = normalize(ticker);
    return FinnhubJson.quote(symbol, api.get("quote", Map.of("symbol", symbol)));
  }

  /**
   * Gets a company's profile.
   *
   * @param ticker the ticker symbol, in any case
   * @return the profile
   * @throws StockDataUnavailableException if the request fails or Finnhub doesn't know the ticker
   */
  CompanyProfile profile(String ticker) throws StockDataUnavailableException {
    return FinnhubJson.profile(api.get("stock/profile2", Map.of("symbol", normalize(ticker))));
  }

  /**
   * Finds US stocks whose ticker or company name matches the query, in Finnhub's order, best
   * match first. A blank query matches nothing and sends no request.
   *
   * @param query what the user typed
   * @return the US matches, each with its exchange
   * @throws StockDataUnavailableException if the search or the symbol list can't be fetched
   */
  List<Stock> search(String query) throws StockDataUnavailableException {
    String wanted = query.trim();
    if (wanted.isEmpty()) {
      return List.of();
    }
    List<FinnhubJson.SearchMatch> matches =
        FinnhubJson.search(api.get("search", Map.of("q", wanted)));
    Map<String, String> usExchanges = usExchanges();
    List<Stock> stocks = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (FinnhubJson.SearchMatch match : matches) {
      String exchange = usExchanges.get(match.symbol());
      if (exchange != null && seen.add(match.symbol())) {
        stocks.add(new Stock(match.symbol(), match.name(), exchange));
      }
    }
    return List.copyOf(stocks);
  }

  /**
   * Returns each US symbol's exchange. Uses the copy in memory or in the cache file if it is
   * less than a day old; otherwise fetches it and saves it. If the fetch fails, an older cached
   * copy is better than nothing, so it is used instead.
   */
  synchronized Map<String, String> usExchanges() throws StockDataUnavailableException {
    Instant now = clock.instant();
    if (exchanges == null) {
      readCache();
    }
    if (exchanges != null && exchangesFetched.plus(SYMBOL_LIST_MAX_AGE).isAfter(now)) {
      return exchanges;
    }
    try {
      exchanges = FinnhubJson.usExchanges(api.get("stock/symbol", Map.of("exchange", "US")));
      exchangesFetched = now;
    } catch (StockDataUnavailableException e) {
      if (exchanges != null) {
        return exchanges;
      }
      throw e;
    }
    writeCache();
    return exchanges;
  }

  /**
   * Loads the cache file if it exists and can be read. The first line says when the list was
   * fetched, and each other line is a symbol and its exchange, separated by a tab.
   */
  private void readCache() {
    if (!Files.isRegularFile(symbolCache)) {
      return;
    }
    try {
      List<String> lines = Files.readAllLines(symbolCache, StandardCharsets.UTF_8);
      if (lines.isEmpty() || !lines.get(0).startsWith(CACHE_HEADER)) {
        return;
      }
      Instant fetched = Instant.parse(lines.get(0).substring(CACHE_HEADER.length()));
      Map<String, String> read = new HashMap<>();
      for (String line : lines.subList(1, lines.size())) {
        int tab = line.indexOf('\t');
        if (tab > 0) {
          read.put(line.substring(0, tab), line.substring(tab + 1));
        }
      }
      exchanges = Map.copyOf(read);
      exchangesFetched = fetched;
    } catch (IOException | DateTimeParseException e) {
      // A broken cache is the same as no cache: the list is fetched again
    }
  }

  /** Saves the list for the next run. Failing to save only costs a fetch next time. */
  private void writeCache() {
    StringBuilder text = new StringBuilder(CACHE_HEADER).append(exchangesFetched).append('\n');
    exchanges.forEach((symbol, exchange) ->
        text.append(symbol).append('\t').append(exchange).append('\n'));
    try {
      Path dir = symbolCache.toAbsolutePath().getParent();
      if (dir != null) {
        Files.createDirectories(dir);
      }
      // Write a copy, then swap it in, so a half-written file is never read
      Path copy = symbolCache.resolveSibling(symbolCache.getFileName() + ".tmp");
      Files.writeString(copy, text, StandardCharsets.UTF_8);
      Files.move(copy, symbolCache, StandardCopyOption.REPLACE_EXISTING,
          StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException e) {
      // Not worth failing a search over
    }
  }

  private static String normalize(String ticker) {
    return ticker.trim().toUpperCase(Locale.ROOT);
  }
}
