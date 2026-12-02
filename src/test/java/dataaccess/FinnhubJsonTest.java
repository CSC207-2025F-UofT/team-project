package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.CompanyProfile;
import entity.Money;
import entity.Quote;
import entity.Stock;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataUnavailableException;

/** Reads the real Finnhub responses saved in {@code src/test/resources/api/}. */
class FinnhubJsonTest {

  // ---- quote ----

  @Test
  void quote_recordedResponse_readsEveryPrice() throws StockDataUnavailableException {
    // Action
    Quote quote = FinnhubJson.quote("AAPL", recorded("finnhub-quote-AAPL.json"));

    // Assertion
    assertEquals(
        new Quote("AAPL", Money.of("348.91"), Money.of("348.00"), Money.of("351.43"),
            Money.of("347.30"), Money.of("343.83"), Instant.ofEpochSecond(1793304000L)),
        quote);
  }

  @Test
  void quote_unknownTicker_throws() {
    // Inputs: what Finnhub sends for a ticker it doesn't know
    String body = "{\"c\":0,\"d\":null,\"dp\":null,\"h\":0,\"l\":0,\"o\":0,\"pc\":0,\"t\":0}";

    // Action / Assertion
    assertThrows(StockDataUnavailableException.class, () -> FinnhubJson.quote("XYZQ", body));
  }

  @Test
  void quote_notJson_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> FinnhubJson.quote("AAPL", "<html>Bad gateway</html>"));
  }

  @Test
  void quote_missingField_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> FinnhubJson.quote("AAPL", "{\"c\":348.91,\"t\":1793304000}"));
  }

  // ---- profile ----

  @Test
  void profile_recordedResponse_readsStockIndustryAndMarketCap()
      throws StockDataUnavailableException {
    // Action
    CompanyProfile profile = FinnhubJson.profile(recorded("finnhub-profile-AAPL.json"));

    // Assertion: the market cap comes in millions, 5017916.605986
    assertEquals(new Stock("AAPL", "Apple Inc.", "NASDAQ"), profile.stock());
    assertEquals("Technology", profile.industry());
    assertEquals(Money.of("5017916605986.00"), profile.marketCap());
  }

  @Test
  void profile_unknownTicker_throws() {
    // Action / Assertion: Finnhub sends an empty object
    assertThrows(StockDataUnavailableException.class, () -> FinnhubJson.profile("{}"));
  }

  @Test
  void profile_noMarketCap_usesZero() throws StockDataUnavailableException {
    // Inputs
    String body = "{\"ticker\":\"TINY\",\"name\":\"Tiny Corp\",\"exchange\":\"NASDAQ NMS\"}";

    // Action / Assertion
    assertEquals(Money.ZERO, FinnhubJson.profile(body).marketCap());
  }

  // ---- search ----

  @Test
  void search_recordedResponse_keepsFinnhubsOrder() throws StockDataUnavailableException {
    // Action
    List<FinnhubJson.SearchMatch> matches =
        FinnhubJson.search(recorded("finnhub-search-AAPL.json"));

    // Assertion
    assertEquals(11, matches.size());
    assertEquals(new FinnhubJson.SearchMatch("AAPL", "Apple Inc."), matches.get(0));
    assertEquals("603020.SS", matches.get(2).symbol());
  }

  @Test
  void search_errorBody_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> FinnhubJson.search("{\"error\":\"Invalid API key.\"}"));
  }

  // ---- usExchanges ----

  @Test
  void usExchanges_recordedSample_mapsEachSymbolToItsExchange()
      throws StockDataUnavailableException {
    // Action
    Map<String, String> exchanges =
        FinnhubJson.usExchanges(recorded("finnhub-us-symbols-sample.json"));

    // Assertion
    assertEquals("NASDAQ", exchanges.get("AAPL"));
    assertEquals("NYSE", exchanges.get("APLE"));
    assertEquals("OTC", exchanges.get("AAPI"));
    assertEquals(7, exchanges.size());
  }

  @Test
  void usExchanges_notAnArray_throws() {
    // Action / Assertion
    assertThrows(StockDataUnavailableException.class,
        () -> FinnhubJson.usExchanges("{\"error\":\"Invalid API key.\"}"));
  }

  // ---- exchange names ----

  @Test
  void exchangeName_nasdaqTiers_becomeNasdaq() {
    // Action / Assertion
    assertEquals("NASDAQ", FinnhubJson.exchangeName("NASDAQ NMS - GLOBAL MARKET"));
    assertEquals("NASDAQ", FinnhubJson.exchangeName("NASDAQ NMS - GLOBAL SELECT"));
  }

  @Test
  void exchangeName_newYorkStockExchange_becomesNyse() {
    // Action / Assertion
    assertEquals("NYSE", FinnhubJson.exchangeName("NEW YORK STOCK EXCHANGE, INC."));
  }

  @Test
  void exchangeName_unknownExchange_isKept() {
    // Action / Assertion
    assertEquals("NYSE ARCA", FinnhubJson.exchangeName("NYSE ARCA"));
  }

  @Test
  void micName_knownCodes_becomeExchangeNames() {
    // Action / Assertion
    assertEquals("NASDAQ", FinnhubJson.micName("XNAS"));
    assertEquals("NYSE", FinnhubJson.micName("XNYS"));
    assertEquals("NYSE Arca", FinnhubJson.micName("ARCX"));
    assertEquals("NYSE American", FinnhubJson.micName("XASE"));
    assertEquals("Cboe", FinnhubJson.micName("BATS"));
    assertEquals("OTC", FinnhubJson.micName("OOTC"));
  }

  @Test
  void micName_unknownOrMissingCode_isKeptOrUs() {
    // Action / Assertion
    assertEquals("TXSE", FinnhubJson.micName("TXSE"));
    assertEquals("US", FinnhubJson.micName(""));
  }

  /** Reads a saved response from {@code src/test/resources/api/}. */
  static String recorded(String fileName) {
    try (InputStream in = FinnhubJsonTest.class.getResourceAsStream("/api/" + fileName)) {
      if (in == null) {
        throw new IllegalStateException("Missing test file /api/" + fileName);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
