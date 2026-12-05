package entity;

import java.time.Instant;
import java.util.Objects;

/**
 * A filled order: who bought or sold how many shares of what, at what price and when.
 *
 * @param ticker symbol of the security traded
 * @param side whether the account bought or sold the shares
 * @param quantity number of shares traded
 * @param pricePerShare the price the shares were traded at
 * @param soldAt the time the trade was executed
 * @param accountId the id of the account that bought or sold the shares
 * @param id unique identifier of this trade
 */
public record Trade(
    String ticker, OrderSide side, long quantity, Money pricePerShare, Instant soldAt,
    String accountId, String id) {

  /**
   * Creates a trade.
   *
   * @throws NullPointerException if any argument but {@code soldAt} is null
   * @throws IllegalArgumentException if {@code quantity} or {@code pricePerShare} isn't
   *     positive
   */
  public Trade {
    Objects.requireNonNull(ticker, "ticker");
    Objects.requireNonNull(side, "side");
    Objects.requireNonNull(pricePerShare, "pricePerShare");
    Objects.requireNonNull(accountId, "accountId");
    Objects.requireNonNull(id, "id");

    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive: " + quantity);
    }
    if (pricePerShare.isZeroOrLess()) {
      throw new IllegalArgumentException("Price per share must be positive: " + pricePerShare);
    }
  }

  /**
   * Returns the quantity times the price per share, without commission.
   *
   * @return the trade's total
   */
  public Money total() {
    return pricePerShare.multiply(Math.toIntExact(quantity));
  }
}
