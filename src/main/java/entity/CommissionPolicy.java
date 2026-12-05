package entity;

/**
 * The rule for what a trade's fee is (Strategy pattern). Buy, sell and order fills ask the
 * policy for the fee instead of knowing it, so the app can switch rules in one place
 * ({@code app.AppBuilder}).
 */
public interface CommissionPolicy {

  /**
   * Returns the fee for one trade.
   *
   * @param quantity the number of shares traded; must be greater than zero
   * @param price the price per share; must not be null or negative
   * @return the fee, zero or more
   * @throws IllegalArgumentException if {@code quantity} isn't greater than zero, or
   *     {@code price} is null or negative
   */
  Money commissionFor(long quantity, Money price);

  /**
   * Checks the arguments every policy takes, so each policy refuses the same bad trades.
   *
   * @param quantity the number of shares traded
   * @param price the price per share
   * @throws IllegalArgumentException if {@code quantity} isn't greater than zero, or
   *     {@code price} is null or negative
   */
  static void checkTrade(long quantity, Money price) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be greater than zero: " + quantity);
    }
    if (price == null || price.isNegative()) {
      throw new IllegalArgumentException("Price must be zero or more: " + price);
    }
  }
}
