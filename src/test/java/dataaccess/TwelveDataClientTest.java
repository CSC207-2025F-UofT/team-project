package dataaccess;

import static dataaccess.FinnhubJsonTest.recorded;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import entity.PricePoint;
import java.time.LocalDate;
import java.util.List;
import okhttp3.HttpUrl;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataUnavailableException;

/**
 * Answers Twelve Data's requests with the recorded responses in {@code src/test/resources/api/}.
 */
class TwelveDataClientTest {

  // The recorded time series covers 2026-09-18 to 2026-10-29
  private static final LocalDate FROM = LocalDate.of(2026, 10, 1);
  private static final LocalDate TO = LocalDate.of(2026, 10, 29);

  private static final String NO_DATA =
      "{\"code\":400,\"message\":\"No data is available on the specified dates. Try setting "
          + "different start/end dates.\",\"status\":\"error\"}";

  private final StubHttp http = new StubHttp()
      .answer("time_series", recorded("twelvedata-time-series-AAPL.json"))
      .answer("quote", recorded("twelvedata-quote-AAPL.json"));

  // ---- dailyHistory ----

  @Test
  void dailyHistory_asksForTheRangeWithEndDateOneDayLater() throws StockDataUnavailableException {
    // Action
    twelveData().dailyHistory(" aapl ", FROM, TO);

    // Assertion: Twelve Data leaves end_date's own day out
    HttpUrl url = http.requests().get(0).url();
    assertEquals("AAPL", url.queryParameter("symbol"));
    assertEquals("1day", url.queryParameter("interval"));
    assertEquals("2026-10-01", url.queryParameter("start_date"));
    assertEquals("2026-10-30", url.queryParameter("end_date"));
    assertEquals("5000", url.queryParameter("outputsize"));
  }

  @Test
  void dailyHistory_returnsOnlyDaysInTheRangeOldestFirst() throws StockDataUnavailableException {
    // Action
    List<PricePoint> points = twelveData().dailyHistory("AAPL", FROM, TO);

    // Assertion
    assertEquals(FROM, points.get(0).date());
    assertEquals(TO, points.get(points.size() - 1).date());
    assertEquals(Money.of("348.91"), points.get(points.size() - 1).close());
    assertTrue(points.stream().allMatch(p -> !p.date().isBefore(FROM) && !p.date().isAfter(TO)));
  }

  @Test
  void dailyHistory_noDataError_isEmpty() throws StockDataUnavailableException {
    // Inputs: what Twelve Data sends for a weekend
    http.answer("time_series", 400, NO_DATA);
    LocalDate saturday = LocalDate.of(2026, 11, 28);

    // Action / Assertion
    assertEquals(List.of(), twelveData().dailyHistory("AAPL", saturday, saturday.plusDays(1)));
  }

  @Test
  void dailyHistory_otherError_throwsWithTwelveDatasMessage() {
    // Inputs: an error inside an HTTP 200 answer
    http.answer("time_series",
        "{\"code\":401,\"message\":\"**apikey** parameter is incorrect\",\"status\":\"error\"}");

    // Action
    StockDataUnavailableException e = assertThrows(StockDataUnavailableException.class,
        () -> twelveData().dailyHistory("AAPL", FROM, TO));

    // Assertion
    assertTrue(e.getMessage().startsWith("Twelve Data error 401"));
  }

  @Test
  void dailyHistory_noDataInsideHttp200_isEmpty() throws StockDataUnavailableException {
    // Inputs
    http.answer("time_series", NO_DATA);

    // Action / Assertion
    assertEquals(List.of(), twelveData().dailyHistory("AAPL", FROM, TO));
  }

  @Test
  void dailyHistory_unknownTicker_throws() {
    // Inputs: what Twelve Data sends for a ticker it doesn't know
    http.answer("time_series", 404,
        "{\"code\":404,\"message\":\"**symbol** or **figi** parameter is missing or invalid.\","
            + "\"status\":\"error\"}");

    // Action / Assertion
    assertThrows(HttpStatusException.class, () -> twelveData().dailyHistory("XYZQQ", FROM, TO));
  }

  @Test
  void dailyHistory_outOfCredits_throws() {
    // Inputs
    http.answer("time_series", 429, "");

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> twelveData().dailyHistory("AAPL", FROM, TO));
  }

  @Test
  void dailyHistory_endBeforeStart_sendsNothing() {
    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> twelveData().dailyHistory("AAPL", TO, FROM));
    assertEquals(0, http.requests().size());
  }

  // ---- quote ----

  @Test
  void quote_readsTheQuote() throws StockDataUnavailableException {
    // Action
    var quote = twelveData().quote("aapl");

    // Assertion
    assertEquals("AAPL", quote.ticker());
    assertEquals(Money.of("348.91"), quote.price());
    assertEquals("AAPL", http.requests().get(0).url().queryParameter("symbol"));
  }

  @Test
  void quote_networkDown_throws() {
    // Inputs
    http.goOffline();

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> twelveData().quote("AAPL"));
  }

  @Test
  void constructor_sendsTheKeyAsAnApikeyAuthorizationHeader()
      throws StockDataUnavailableException {
    // Inputs
    TwelveDataClient client = new TwelveDataClient(http.http(), "td-key");

    // Action
    client.quote("AAPL");

    // Assertion
    assertEquals("apikey td-key", http.requests().get(0).header("Authorization"));
    assertNull(http.requests().get(0).url().queryParameter("apikey"));
  }

  private TwelveDataClient twelveData() {
    return new TwelveDataClient(http.client("Twelve Data", TwelveDataClient.BASE_URL));
  }
}
