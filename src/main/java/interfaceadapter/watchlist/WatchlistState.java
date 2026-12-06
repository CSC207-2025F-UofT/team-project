package interfaceadapter.watchlist;

import java.util.List;
import java.util.Objects;

/**
 * What the Dashboard's watchlist panel and Stock detail's watchlist button show. Money is in
 * cents; the screens format it.
 *
 * @param rows the stocks on the list, oldest first
 * @param message what the last add or remove did, or {@code null}
 * @param error why the last request failed, or {@code null}
 */
public record WatchlistState(List<Row> rows, String message, String error) {

  /** An empty list with nothing to say, as before loading and after logout. */
  public static final WatchlistState EMPTY = new WatchlistState(List.of(), null, null);

  /**
   * Creates the state.
   *
   * @throws NullPointerException if {@code rows} is null
   */
  public WatchlistState {
    rows = List.copyOf(Objects.requireNonNull(rows, "rows"));
  }

  /**
   * Returns whether a ticker is on the list.
   *
   * @param ticker the ticker, in upper case
   * @return {@code true} if a row has this ticker
   */
  public boolean contains(String ticker) {
    return rows.stream().anyMatch(row -> row.ticker().equalsIgnoreCase(ticker));
  }

  /**
   * One stock on the list.
   *
   * @param ticker the stock's ticker
   * @param priced whether a price was fetched; if not, the other numbers are 0
   * @param priceCents the current price, in cents
   * @param changeCents today's change, in cents
   * @param changePercent today's change in percent, such as {@code 1.25}
   */
  public record Row(
      String ticker, boolean priced, long priceCents, long changeCents, double changePercent) {
  }
}
