package dataaccess;

import entity.CompanyProfile;
import entity.Money;
import entity.Quote;
import entity.Stock;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import usecase.shared.StockDataUnavailableException;

/**
 * Turns Finnhub responses into entities. Used by the Finnhub gateway for live responses and by
 * {@link FakeStockDataGateway} for recorded ones, so both read them the same way.
 */
final class FinnhubJson {

  /** One {@code /search} result: a symbol and its company name, without the exchange. */
  record SearchMatch(String symbol, String name) {}

  private FinnhubJson() {}

  /**
   * Reads a {@code /quote} response.
   *
   * @param ticker the ticker the quote was asked for; Finnhub doesn't repeat it
   * @param body the response body
   * @return the quote
   * @throws StockDataUnavailableException if the body isn't a quote, or is Finnhub's all-zero
   *     answer for a ticker it doesn't know
   */
  static Quote quote(String ticker, String body) throws StockDataUnavailableException {
    JSONObject json = object(body);
    try {
      if (json.optLong("t", 0) == 0 || json.optDouble("c", 0) <= 0) {
        throw new StockDataUnavailableException("Finnhub has no quote for " + ticker);
      }
      return new Quote(
          ticker,
          money(json, "c"),
          money(json, "o"),
          money(json, "h"),
          money(json, "l"),
          money(json, "pc"),
          Instant.ofEpochSecond(json.getLong("t")));
    } catch (RuntimeException e) { // a JSONException, or a value an entity rejects
      throw new StockDataUnavailableException("Unexpected Finnhub quote for " + ticker, e);
    }
  }

  /**
   * Reads a {@code /stock/profile2} response.
   *
   * @param body the response body
   * @return the profile, with the exchange shortened by {@link #exchangeName}
   * @throws StockDataUnavailableException if the body isn't a profile, or is the empty object
   *     Finnhub sends for a ticker it doesn't know
   */
  static CompanyProfile profile(String body) throws StockDataUnavailableException {
    JSONObject json = object(body);
    if (!json.has("ticker")) {
      throw new StockDataUnavailableException("Finnhub has no profile for this ticker");
    }
    try {
      Stock stock =
          new Stock(
              json.getString("ticker"),
              json.getString("name"),
              exchangeName(json.getString("exchange")));
      // Finnhub gives the market cap in millions of dollars, and leaves it out when unknown
      String millions =
          json.isNull("marketCapitalization") ? "0" : json.get("marketCapitalization").toString();
      BigDecimal marketCap = new BigDecimal(millions).movePointRight(6);
      return new CompanyProfile(
          stock,
          json.optString("finnhubIndustry", ""),
          Money.of(marketCap.setScale(2, RoundingMode.HALF_EVEN).toPlainString()));
    } catch (RuntimeException e) { // a JSONException, or a value an entity rejects
      throw new StockDataUnavailableException("Unexpected Finnhub profile", e);
    }
  }

  /**
   * Reads a {@code /search} response. Finnhub doesn't say which exchange each result trades on;
   * look that up in {@link #usExchanges}.
   *
   * @param body the response body
   * @return the results in Finnhub's order, best match first
   * @throws StockDataUnavailableException if the body isn't a search result
   */
  static List<SearchMatch> search(String body) throws StockDataUnavailableException {
    JSONObject json = object(body);
    try {
      JSONArray results = json.getJSONArray("result");
      List<SearchMatch> matches = new ArrayList<>();
      for (int i = 0; i < results.length(); i++) {
        JSONObject result = results.getJSONObject(i);
        matches.add(new SearchMatch(result.getString("symbol"), result.getString("description")));
      }
      return List.copyOf(matches);
    } catch (JSONException e) {
      throw new StockDataUnavailableException("Unexpected Finnhub search result", e);
    }
  }

  /**
   * Reads a {@code /stock/symbol?exchange=US} response: every US-listed symbol and where it
   * trades.
   *
   * @param body the response body, a JSON array
   * @return each symbol's exchange name, from {@link #micName}
   * @throws StockDataUnavailableException if the body isn't a symbol list
   */
  static Map<String, String> usExchanges(String body) throws StockDataUnavailableException {
    try {
      JSONArray symbols = new JSONArray(body);
      Map<String, String> exchanges = new HashMap<>();
      for (int i = 0; i < symbols.length(); i++) {
        JSONObject symbol = symbols.getJSONObject(i);
        exchanges.put(symbol.getString("symbol"), micName(symbol.optString("mic", "")));
      }
      return Map.copyOf(exchanges);
    } catch (JSONException e) {
      throw new StockDataUnavailableException("Unexpected Finnhub symbol list", e);
    }
  }

  /**
   * Shortens Finnhub's exchange name to the one users know, for example {@code "NASDAQ NMS -
   * GLOBAL MARKET"} to {@code "NASDAQ"}. Names it doesn't recognize are kept as they are.
   */
  static String exchangeName(String finnhubExchange) {
    if (finnhubExchange.startsWith("NASDAQ")) {
      return "NASDAQ";
    }
    if (finnhubExchange.startsWith("NEW YORK STOCK EXCHANGE")) {
      return "NYSE";
    }
    return finnhubExchange;
  }

  /**
   * Turns a market identifier code from the symbol list into the exchange name users know, for
   * example {@code "XNAS"} to {@code "NASDAQ"}. Codes it doesn't recognize are kept as they are.
   */
  static String micName(String mic) {
    return switch (mic) {
      case "XNAS" -> "NASDAQ";
      case "XNYS" -> "NYSE";
      case "ARCX" -> "NYSE Arca";
      case "XASE" -> "NYSE American";
      case "BATS" -> "Cboe";
      case "OOTC" -> "OTC";
      case "" -> "US";
      default -> mic;
    };
  }

  /**
   * Reads a price, rounding it to whole cents. Goes through the number's text so that, for
   * example, 346.715 rounds to 346.72 rather than being misread as 346.71499999.
   */
  static Money money(JSONObject json, String key) {
    BigDecimal value = new BigDecimal(json.get(key).toString());
    return Money.of(value.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
  }

  private static JSONObject object(String body) throws StockDataUnavailableException {
    try {
      return new JSONObject(body);
    } catch (JSONException e) {
      throw new StockDataUnavailableException("Finnhub sent something that isn't JSON", e);
    }
  }
}
