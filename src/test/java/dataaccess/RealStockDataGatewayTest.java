package dataaccess;

import static dataaccess.FinnhubJsonTest.recorded;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import entity.PricePoint;
import entity.Quote;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import okhttp3.HttpUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.shared.StockDataUnavailableException;

/**
 * Answers both services' requests with the recorded responses in {@code src/test/resources/api/}.
 * The recorded history covers 2026-09-18 to 2026-10-29, so "today" is 2026-10-29.
 */
class RealStockDataGatewayTest {

  private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
  private static final LocalDate TODAY = LocalDate.of(2026, 10, 29);

  @TempDir Path dir;

  private final StubHttp finnhubHttp = new StubHttp()
      .answer("quote", recorded("finnhub-quote-AAPL.json"))
      .answer("stock/profile2", recorded("finnhub-profile-AAPL.json"))
      .answer("search", recorded("finnhub-search-AAPL.json"))
      .answer("stock/symbol", recorded("finnhub-us-symbols-sample.json"));

  private final StubHttp twelveDataHttp = new StubHttp()
      .answer("time_series", recorded("twelvedata-time-series-AAPL.json"))
      .answer("quote", recorded("twelvedata-quote-AAPL.json"));

  // 4 pm in New York, after the market closes
  private final MovableClock clock =
      new MovableClock(TODAY.atTime(16, 0).atZone(NEW_YORK).toInstant(), NEW_YORK);

  private RealStockDataGateway gateway;

  @BeforeEach
  void setUp() {
    gateway = new RealStockDataGateway(
        new FinnhubClient(finnhubHttp.client("Finnhub", FinnhubClient.BASE_URL), clock,
            dir.resolve("symbols.tsv")),
        new TwelveDataClient(twelveDataHttp.client("Twelve Data", TwelveDataClient.BASE_URL)),
        clock);
  }

  // ---- search, quote and profile ----

  @Test
  void search_usesFinnhub() throws StockDataUnavailableException {
    // Action / Assertion
    assertEquals("AAPL", gateway.search("apple").get(0).ticker());
    assertEquals(0, twelveDataHttp.requests().size());
  }

  @Test
  void getProfile_usesFinnhub() throws StockDataUnavailableException {
    // Action / Assertion
    assertEquals("Apple Inc.", gateway.getProfile("AAPL").stock().name());
  }

  @Test
  void getQuote_finnhubWorks_usesOnlyFinnhub() throws StockDataUnavailableException {
    // Action
    Quote quote = gateway.getQuote("AAPL");

    // Assertion: Finnhub's quote time, not Twelve Data's
    assertEquals(Instant.ofEpochSecond(1793304000L), quote.time());
    assertEquals(0, twelveDataHttp.requests().size());
  }

  @Test
  void getQuote_finnhubFails_usesTwelveData() throws StockDataUnavailableException {
    // Inputs
    finnhubHttp.answer("quote", 429, "");

    // Action
    Quote quote = gateway.getQuote("AAPL");

    // Assertion: Twelve Data's quote time
    assertEquals(Instant.ofEpochSecond(1793303940L), quote.time());
    assertEquals(Money.of("348.91"), quote.price());
  }

  @Test
  void getQuote_bothFail_throwsWithBothReasons() {
    // Inputs
    finnhubHttp.answer("quote", 429, "");
    twelveDataHttp.goOffline();

    // Action
    StockDataUnavailableException e =
        assertThrows(StockDataUnavailableException.class, () -> gateway.getQuote("AAPL"));

    // Assertion
    assertTrue(e.getMessage().contains("HTTP 429"));
    assertTrue(e.getMessage().contains("could not reach Twelve Data"));
    assertEquals(1, e.getSuppressed().length);
  }

  // ---- getDailyHistory ----

  @Test
  void getDailyHistory_firstRequest_fetchesOneYearEndingToday()
      throws StockDataUnavailableException {
    // Action: the 1M chart
    gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);

    // Assertion: Twelve Data's end date is one day after the last day wanted
    HttpUrl url = twelveDataHttp.requests().get(0).url();
    assertEquals("2025-10-29", url.queryParameter("start_date"));
    assertEquals("2026-10-30", url.queryParameter("end_date"));
  }

  @Test
  void getDailyHistory_otherRangesSameDay_comeFromTheFirstFetch()
      throws StockDataUnavailableException {
    // Action: 1M, then 6M and 1Y, as when the user switches chart ranges
    List<PricePoint> oneMonth = gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);
    gateway.getDailyHistory("aapl", TODAY.minusMonths(6), TODAY);
    List<PricePoint> oneYear = gateway.getDailyHistory("AAPL", TODAY.minusYears(1), TODAY);

    // Assertion
    assertEquals(1, twelveDataHttp.count("/time_series"));
    assertEquals(TODAY.minusMonths(1), oneMonth.get(0).date());
    assertEquals(LocalDate.of(2026, 9, 18), oneYear.get(0).date());
    assertEquals(TODAY, oneYear.get(oneYear.size() - 1).date());
  }

  @Test
  void getDailyHistory_nextDay_fetchesAgain() throws StockDataUnavailableException {
    // Action
    gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);
    clock.advance(Duration.ofDays(1));
    gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);

    // Assertion
    assertEquals(2, twelveDataHttp.count("/time_series"));
  }

  @Test
  void getDailyHistory_moreThanOneYearBack_fetchesFurtherAndKeepsIt()
      throws StockDataUnavailableException {
    // Action
    gateway.getDailyHistory("AAPL", LocalDate.of(2024, 1, 2), TODAY);
    gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);

    // Assertion
    assertEquals("2024-01-02",
        twelveDataHttp.requests().get(0).url().queryParameter("start_date"));
    assertEquals(1, twelveDataHttp.count("/time_series"));
  }

  @Test
  void getDailyHistory_eachTickerHasItsOwnHistory() throws StockDataUnavailableException {
    // Action
    gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);
    gateway.getDailyHistory("MSFT", TODAY.minusMonths(1), TODAY);

    // Assertion
    assertEquals(2, twelveDataHttp.count("/time_series"));
    assertEquals("MSFT", twelveDataHttp.requests().get(1).url().queryParameter("symbol"));
  }

  @Test
  void getDailyHistory_twelveDataFailsNextDay_usesYesterdaysHistory()
      throws StockDataUnavailableException {
    // Inputs
    List<PricePoint> yesterday = gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);
    clock.advance(Duration.ofDays(1));
    twelveDataHttp.answer("time_series", 429, "");

    // Action
    List<PricePoint> today = gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY);

    // Assertion
    assertEquals(yesterday, today);
    assertEquals(2, twelveDataHttp.count("/time_series"));
  }

  @Test
  void getDailyHistory_twelveDataFailsWithNothingSaved_throws() {
    // Inputs
    twelveDataHttp.answer("time_series", 429, "");

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> gateway.getDailyHistory("AAPL", TODAY.minusMonths(1), TODAY));
  }

  @Test
  void getDailyHistory_endBeforeStart_throws() {
    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> gateway.getDailyHistory("AAPL", TODAY, TODAY.minusDays(1)));
  }

  @Test
  void create_callsNothingUntilUsed() {
    // Action / Assertion: nothing is fetched until a method is called
    RealStockDataGateway.create("fh", "td", clock, dir);
    assertEquals(0, dir.toFile().list().length);
  }
}
