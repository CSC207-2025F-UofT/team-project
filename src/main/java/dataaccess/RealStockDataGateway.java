package dataaccess;

import entity.CompanyProfile;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import okhttp3.OkHttpClient;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * The stock data gateway for real data mode: Finnhub for search, quotes and profiles, Twelve
 * Data for daily history and for quotes when Finnhub fails.
 *
 * <p>Twelve Data's free plan allows only 8 requests a minute, so each ticker's history is
 * fetched at most once a day, a year at a time so that every chart range comes from the same
 * fetch. If Twelve Data fails, the last history fetched is used instead, however old.
 */
public class RealStockDataGateway implements StockDataGateway {

  /** How far back each history fetch goes: the chart's longest range. */
  static final Period HISTORY_WINDOW = Period.ofYears(1);

  /** The file, in the data folder, where the US symbol list is saved between runs. */
  static final String SYMBOL_CACHE_FILE = "finnhub-us-symbols.tsv";

  /** One ticker's saved history: the day it was fetched and the days it covers. */
  private record CachedHistory(LocalDate fetchedOn, LocalDate from, List<PricePoint> points) {}

  private final FinnhubClient finnhub;
  private final TwelveDataClient twelveData;
  private final Clock clock;
  private final Map<String, CachedHistory> histories = new HashMap<>();

  /**
   * Creates the gateway. Both services share one HTTP client, so they reuse its connections.
   *
   * @param finnhubKey the Finnhub API key
   * @param twelveDataKey the Twelve Data API key
   * @param clock decides which day "today" is; pass one in the {@code America/New_York} zone,
   *     where US trading days start and end
   * @param dataDir the folder for the US symbol list cache, e.g. {@code data}
   * @return the gateway
   */
  public static RealStockDataGateway create(
      String finnhubKey, String twelveDataKey, Clock clock, Path dataDir) {
    OkHttpClient http = ApiClient.defaultHttpClient();
    return new RealStockDataGateway(
        new FinnhubClient(http, finnhubKey, clock, dataDir.resolve(SYMBOL_CACHE_FILE)),
        new TwelveDataClient(http, twelveDataKey),
        clock);
  }

  /** Creates a gateway around the given clients; {@link #create} builds them for the app. */
  RealStockDataGateway(FinnhubClient finnhub, TwelveDataClient twelveData, Clock clock) {
    this.finnhub = Objects.requireNonNull(finnhub, "finnhub");
    this.twelveData = Objects.requireNonNull(twelveData, "twelveData");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * {@inheritDoc}
   *
   * <p>Only US listings are returned, in Finnhub's order. A blank query matches nothing.
   */
  @Override
  public List<Stock> search(String query) throws StockDataUnavailableException {
    return finnhub.search(query);
  }

  /**
   * {@inheritDoc}
   *
   * <p>Comes from Finnhub, or from Twelve Data if Finnhub fails.
   */
  @Override
  public Quote getQuote(String ticker) throws StockDataUnavailableException {
    try {
      return finnhub.quote(ticker);
    } catch (StockDataUnavailableException finnhubFailure) {
      try {
        return twelveData.quote(ticker);
      } catch (StockDataUnavailableException twelveDataFailure) {
        StockDataUnavailableException both = new StockDataUnavailableException(
            "No quote for " + ticker + ": " + finnhubFailure.getMessage() + "; "
                + twelveDataFailure.getMessage(), finnhubFailure);
        both.addSuppressed(twelveDataFailure);
        throw both;
      }
    }
  }

  @Override
  public CompanyProfile getProfile(String ticker) throws StockDataUnavailableException {
    return finnhub.profile(ticker);
  }

  /**
   * {@inheritDoc}
   *
   * <p>Fetches a year of history, or more if asked for more, at most once a day per ticker, and
   * answers later requests that day from it. If Twelve Data fails, answers from the last history
   * fetched, however old, and throws only if there is none.
   *
   * @throws IllegalArgumentException if {@code to} is before {@code from}
   */
  @Override
  public synchronized List<PricePoint> getDailyHistory(
      String ticker, LocalDate from, LocalDate to) throws StockDataUnavailableException {
    if (to.isBefore(from)) {
      throw new IllegalArgumentException("End date " + to + " is before start date " + from);
    }
    String symbol = ticker.trim().toUpperCase(Locale.ROOT);
    LocalDate today = LocalDate.now(clock);
    CachedHistory cached = histories.get(symbol);
    boolean fresh = cached != null
        && cached.fetchedOn().equals(today)
        && !from.isBefore(cached.from())
        && !to.isAfter(today);
    if (!fresh) {
      LocalDate fetchFrom = earliest(from, today.minus(HISTORY_WINDOW));
      LocalDate fetchTo = to.isAfter(today) ? to : today;
      try {
        cached = new CachedHistory(
            today, fetchFrom, twelveData.dailyHistory(symbol, fetchFrom, fetchTo));
        histories.put(symbol, cached);
      } catch (StockDataUnavailableException e) {
        if (cached == null) {
          throw e;
        }
        // Twelve Data is down or out of credits: an older history is better than none
      }
    }
    return between(cached.points(), from, to);
  }

  private static LocalDate earliest(LocalDate a, LocalDate b) {
    return a.isBefore(b) ? a : b;
  }

  private static List<PricePoint> between(List<PricePoint> points, LocalDate from, LocalDate to) {
    List<PricePoint> inRange = new ArrayList<>();
    for (PricePoint point : points) {
      if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
        inRange.add(point);
      }
    }
    return List.copyOf(inRange);
  }
}
