package usecase.watchlist;

import entity.Money;
import java.math.BigDecimal;

/**
 * One stock on the watchlist with its latest price. When no price could be fetched, the
 * three price fields are {@code null} and the stock stays on the list.
 *
 * @param ticker the stock's ticker
 * @param price the current price, or {@code null} if unavailable
 * @param change today's change from the previous close, or {@code null} if unavailable
 * @param changePercent today's change in percent, such as {@code 1.25}, or {@code null}
 */
public record WatchlistItem(
    String ticker, Money price, Money change, BigDecimal changePercent) {

  /**
   * Returns whether a price was fetched.
   *
   * @return {@code true} if the price fields are set
   */
  public boolean hasPrice() {
    return price != null;
  }
}
