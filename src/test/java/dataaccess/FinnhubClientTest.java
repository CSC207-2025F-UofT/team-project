package dataaccess;

import static dataaccess.FinnhubJsonTest.recorded;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import entity.Stock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.shared.StockDataUnavailableException;

/** Answers Finnhub's requests with the recorded responses in {@code src/test/resources/api/}. */
class FinnhubClientTest {

  private static final Instant NOW = Instant.parse("2026-12-01T15:00:00Z");

  @TempDir Path dir;

  private final StubHttp http = new StubHttp()
      .answer("quote", recorded("finnhub-quote-AAPL.json"))
      .answer("stock/profile2", recorded("finnhub-profile-AAPL.json"))
      .answer("search", recorded("finnhub-search-AAPL.json"))
      .answer("stock/symbol", recorded("finnhub-us-symbols-sample.json"));

  private final MovableClock clock = new MovableClock(NOW);

  // ---- quote and profile ----

  @Test
  void quote_asksForTheTickerInUpperCase() throws StockDataUnavailableException {
    // Action
    var quote = finnhub().quote(" aapl ");

    // Assertion
    assertEquals("AAPL", quote.ticker());
    assertEquals(Money.of("348.91"), quote.price());
    assertEquals("AAPL", http.requests().get(0).url().queryParameter("symbol"));
  }

  @Test
  void quote_finnhubFails_throws() {
    // Inputs
    http.answer("quote", 429, "{\"error\":\"API limit reached\"}");

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> finnhub().quote("AAPL"));
  }

  @Test
  void profile_readsTheProfile() throws StockDataUnavailableException {
    // Action / Assertion
    assertEquals(new Stock("AAPL", "Apple Inc.", "NASDAQ"), finnhub().profile("aapl").stock());
    assertTrue(http.requests().get(0).url().encodedPath().endsWith("/stock/profile2"));
  }

  // ---- search ----

  @Test
  void search_keepsUsListingsInFinnhubsOrderWithTheirExchange()
      throws StockDataUnavailableException {
    // Action
    List<Stock> stocks = finnhub().search("apple");

    // Assertion: 603020.SS and the other foreign listings are dropped, and so is PAPL, which
    // isn't in the recorded sample of the symbol list
    assertEquals(
        List.of(
            new Stock("AAPL", "Apple Inc.", "NASDAQ"),
            new Stock("APLE", "Apple Hospitality REIT Inc", "NYSE"),
            new Stock("MLP", "Maui Land & Pineapple Company Inc", "NYSE"),
            new Stock("AAPI", "Apple iSports Group Inc", "OTC"),
            new Stock("SUNE", "Pineapple Energy Inc", "NASDAQ")),
        stocks);
  }

  @Test
  void search_blankQuery_sendsNoRequest() throws StockDataUnavailableException {
    // Action / Assertion
    assertEquals(List.of(), finnhub().search("   "));
    assertEquals(0, http.requests().size());
  }

  @Test
  void search_twiceInOneDay_fetchesTheSymbolListOnce() throws StockDataUnavailableException {
    // Inputs
    FinnhubClient finnhub = finnhub();

    // Action
    finnhub.search("apple");
    clock.advance(Duration.ofHours(23));
    finnhub.search("apple");

    // Assertion
    assertEquals(2, http.count("/search"));
    assertEquals(1, http.count("/stock/symbol"));
  }

  @Test
  void search_aDayLater_fetchesTheSymbolListAgain() throws StockDataUnavailableException {
    // Inputs
    FinnhubClient finnhub = finnhub();

    // Action
    finnhub.search("apple");
    clock.advance(Duration.ofDays(1));
    finnhub.search("apple");

    // Assertion
    assertEquals(2, http.count("/stock/symbol"));
  }

  @Test
  void search_nextRunTheSameDay_usesTheCacheFile() throws StockDataUnavailableException {
    // Inputs: one run fetches the list and saves it
    finnhub().search("apple");

    // Action: a new client, as when the app starts again
    List<Stock> stocks = finnhub().search("apple");

    // Assertion
    assertEquals(1, http.count("/stock/symbol"));
    assertEquals(5, stocks.size());
  }

  @Test
  void search_cacheFileIsOldAndFinnhubFails_usesTheOldList() throws Exception {
    // Inputs: a cache from two days ago, and Finnhub refusing the new list
    Files.writeString(cache(), "# fetched 2026-11-29T15:00:00Z\nAAPL\tNASDAQ\n",
        StandardCharsets.UTF_8);
    http.answer("stock/symbol", 429, "");

    // Action
    List<Stock> stocks = finnhub().search("apple");

    // Assertion
    assertEquals(List.of(new Stock("AAPL", "Apple Inc.", "NASDAQ")), stocks);
    assertEquals(1, http.count("/stock/symbol"));
  }

  @Test
  void search_noListAndFinnhubFails_throws() {
    // Inputs
    http.answer("stock/symbol", 500, "");

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> finnhub().search("apple"));
  }

  @Test
  void search_brokenCacheFile_fetchesTheListAgain() throws Exception {
    // Inputs
    Files.writeString(cache(), "not a cache file\n", StandardCharsets.UTF_8);

    // Action
    finnhub().search("apple");

    // Assertion: the list was fetched and the cache rewritten
    assertEquals(1, http.count("/stock/symbol"));
    assertTrue(Files.readString(cache()).startsWith("# fetched 2026-12-01T15:00:00Z\n"));
  }

  @Test
  void search_cacheFolderMissing_createsIt() throws Exception {
    // Inputs
    Path nested = dir.resolve("data").resolve("finnhub-us-symbols.tsv");

    // Action
    new FinnhubClient(http.client("Finnhub", FinnhubClient.BASE_URL), clock, nested)
        .search("apple");

    // Assertion: 7 symbols plus the header line
    assertEquals(8, Files.readAllLines(nested).size());
  }

  // ---- helpers ----

  private FinnhubClient finnhub() {
    return new FinnhubClient(http.client("Finnhub", FinnhubClient.BASE_URL), clock, cache());
  }

  private Path cache() {
    return dir.resolve("finnhub-us-symbols.tsv");
  }

  /** A clock the test can move forward. */
  private static final class MovableClock extends Clock {
    private Instant now;

    MovableClock(Instant now) {
      this.now = now;
    }

    void advance(Duration duration) {
      now = now.plus(duration);
    }

    @Override
    public Instant instant() {
      return now;
    }

    @Override
    public ZoneId getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
      throw new UnsupportedOperationException();
    }
  }
}
