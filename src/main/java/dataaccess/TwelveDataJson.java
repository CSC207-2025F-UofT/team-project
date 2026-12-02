package dataaccess;

import entity.Money;
import entity.PricePoint;
import entity.Quote;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import usecase.shared.StockDataUnavailableException;

/**
 * Turns Twelve Data responses into entities. Used by the Twelve Data gateway for live responses
 * and by {@link FakeStockDataGateway} for recorded ones, so both read them the same way.
 *
 * <p>Twelve Data reports problems in the body as {@code {"status": "error", "code": 400,
 * "message": "..."}}, usually with the same HTTP status, so every method checks for that first.
 */
final class TwelveDataJson {

  private TwelveDataJson() {}

  /**
   * Reads a {@code /time_series} response with {@code interval=1day}, which lists days newest
   * first.
   *
   * @param body the response body
   * @return one point per trading day, oldest first
   * @throws StockDataUnavailableException if the body is an error or not a time series
   */
  static List<PricePoint> timeSeries(String body) throws StockDataUnavailableException {
    JSONObject json = object(body);
    try {
      JSONArray values = json.getJSONArray("values");
      List<PricePoint> points = new ArrayList<>();
      for (int i = values.length() - 1; i >= 0; i--) {
        JSONObject day = values.getJSONObject(i);
        points.add(
            new PricePoint(
                LocalDate.parse(day.getString("datetime")),
                money(day, "open"),
                money(day, "high"),
                money(day, "low"),
                money(day, "close"),
                Long.parseLong(day.getString("volume"))));
      }
      return List.copyOf(points);
    } catch (RuntimeException e) { // a JSONException, or a value an entity rejects
      throw new StockDataUnavailableException("Unexpected Twelve Data time series", e);
    }
  }

  /**
   * Reads a {@code /quote} response. Twelve Data's quote has no separate latest price, so the
   * price is its {@code close}, which during trading hours is the latest trade.
   *
   * @param body the response body
   * @return the quote
   * @throws StockDataUnavailableException if the body is an error or not a quote
   */
  static Quote quote(String body) throws StockDataUnavailableException {
    JSONObject json = object(body);
    try {
      long time =
          json.has("last_quote_at") ? json.getLong("last_quote_at") : json.getLong("timestamp");
      return new Quote(
          json.getString("symbol"),
          money(json, "close"),
          money(json, "open"),
          money(json, "high"),
          money(json, "low"),
          money(json, "previous_close"),
          Instant.ofEpochSecond(time));
    } catch (RuntimeException e) { // a JSONException, or a value an entity rejects
      throw new StockDataUnavailableException("Unexpected Twelve Data quote", e);
    }
  }

  /**
   * Returns whether the response is Twelve Data's "no data for these dates" error, which the
   * gateway treats as an empty history rather than a failure.
   *
   * @param body the response body
   * @return true for that error
   */
  static boolean isNoDataError(String body) {
    try {
      JSONObject json = new JSONObject(body);
      return "error".equals(json.optString("status"))
          && json.optString("message").startsWith("No data is available");
    } catch (JSONException e) {
      return false;
    }
  }

  /** Reads a price, rounding it to whole cents. Twelve Data sends prices as strings. */
  private static Money money(JSONObject json, String key) {
    BigDecimal value = new BigDecimal(json.get(key).toString());
    return Money.of(value.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
  }

  private static JSONObject object(String body) throws StockDataUnavailableException {
    JSONObject json;
    try {
      json = new JSONObject(body);
    } catch (JSONException e) {
      throw new StockDataUnavailableException("Twelve Data sent something that isn't JSON", e);
    }
    if ("error".equals(json.optString("status"))) {
      throw new StockDataUnavailableException(
          "Twelve Data error " + json.optInt("code") + ": " + json.optString("message"));
    }
    return json;
  }
}
