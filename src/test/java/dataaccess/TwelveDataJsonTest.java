package dataaccess;

import static dataaccess.FinnhubJsonTest.recorded;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import entity.PricePoint;
import entity.Quote;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataUnavailableException;

/** Reads the real Twelve Data responses saved in {@code src/test/resources/api/}. */
class TwelveDataJsonTest {

  private static final String NO_DATA =
      "{\"code\":400,\"message\":\"No data is available on the specified dates. Try setting "
          + "different start/end dates.\",\"status\":\"error\"}";
  private static final String OUT_OF_CREDITS =
      "{\"code\":429,\"message\":\"You have run out of API credits for the current minute.\","
          + "\"status\":\"error\"}";

  // ---- timeSeries ----

  @Test
  void timeSeries_recordedResponse_returnsDaysOldestFirst() throws StockDataUnavailableException {
    // Action
    List<PricePoint> points =
        TwelveDataJson.timeSeries(recorded("twelvedata-time-series-AAPL.json"));

    // Assertion: the response lists 2026-10-29 first
    PricePoint last = points.get(points.size() - 1);
    assertEquals(
        new PricePoint(LocalDate.of(2026, 10, 29), Money.of("348.00"), Money.of("351.43"),
            Money.of("347.30"), Money.of("348.91"), 41_340_227L),
        last);
    assertTrue(points.get(0).date().isBefore(last.date()));
  }

  @Test
  void timeSeries_errorResponse_throwsWithTwelveDatasMessage() {
    // Action
    StockDataUnavailableException e = assertThrows(StockDataUnavailableException.class,
        () -> TwelveDataJson.timeSeries(OUT_OF_CREDITS));

    // Assertion
    assertTrue(e.getMessage().contains("429"));
  }

  @Test
  void timeSeries_notJson_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> TwelveDataJson.timeSeries(""));
  }

  @Test
  void timeSeries_badPrice_throws() {
    // Inputs
    String body = "{\"values\":[{\"datetime\":\"2026-10-29\",\"open\":\"0\",\"high\":\"1\","
        + "\"low\":\"1\",\"close\":\"1\",\"volume\":\"5\"}]}";

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> TwelveDataJson.timeSeries(body));
  }

  // ---- quote ----

  @Test
  void quote_recordedResponse_usesCloseAsThePrice() throws StockDataUnavailableException {
    // Action
    Quote quote = TwelveDataJson.quote(recorded("twelvedata-quote-AAPL.json"));

    // Assertion
    assertEquals(
        new Quote("AAPL", Money.of("348.91"), Money.of("348.00"), Money.of("351.43"),
            Money.of("347.30"), Money.of("343.83"), Instant.ofEpochSecond(1793303940L)),
        quote);
  }

  @Test
  void quote_withoutLastQuoteTime_usesTimestamp() throws StockDataUnavailableException {
    // Inputs
    String body = "{\"symbol\":\"AAPL\",\"timestamp\":1793280600,\"open\":\"348\","
        + "\"high\":\"351\",\"low\":\"347\",\"close\":\"349\",\"previous_close\":\"344\"}";

    // Action / Assertion
    assertEquals(Instant.ofEpochSecond(1793280600L), TwelveDataJson.quote(body).time());
  }

  @Test
  void quote_errorResponse_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> TwelveDataJson.quote(OUT_OF_CREDITS));
  }

  // ---- isNoDataError ----

  @Test
  void isNoDataError_noDataResponse_isTrue() {
    // Action / Assertion
    assertTrue(TwelveDataJson.isNoDataError(NO_DATA));
  }

  @Test
  void isNoDataError_otherErrorsAndData_areFalse() {
    // Action / Assertion
    assertFalse(TwelveDataJson.isNoDataError(OUT_OF_CREDITS));
    assertFalse(TwelveDataJson.isNoDataError(recorded("twelvedata-quote-AAPL.json")));
    assertFalse(TwelveDataJson.isNoDataError("not json"));
  }
}
