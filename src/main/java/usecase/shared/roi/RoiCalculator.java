package usecase.shared.roi;

/**
 * Estimates the one-year return of an investment. Used by both the Estimate ROI and the Compare
 * Two Stocks use cases, so that they always calculate returns the same way.
 */
public final class RoiCalculator {
  private RoiCalculator() {
    // Only static methods; no instances.
  }

  /**
   * Estimates the value of an investment after one year. The amount buys as many whole shares as
   * possible at the current price, and the shares are assumed to keep growing at their average
   * yearly rate over the history. Leftover cash does not grow.
   *
   * @param amount The dollar amount to invest; must be positive
   * @param oldPrice The price at the start of the history; must be positive
   * @param currentPrice The price today; must be positive
   * @param historyYears The length of the history in years, which may be a fraction of a
   *     year; must be positive
   * @return The estimate (with zero shares if the amount is less than one share's price)
   */
  public static RoiEstimate estimate(double amount, double oldPrice, double currentPrice,
                                     double historyYears) {
    final int shares = (int) (amount / currentPrice);

    // Average yearly growth rate over the history (compound annual growth rate).
    final double annualReturn = Math.pow(currentPrice / oldPrice, 1.0 / historyYears) - 1;

    final double profit = shares * currentPrice * annualReturn;
    return new RoiEstimate(shares, currentPrice, amount + profit, profit, profit / amount * 100);
  }
}
