package usecase.shared.roi;

/**
 * The estimated one-year result of investing an amount in a stock, buying whole shares only.
 */
public class RoiEstimate {
  private final int shares;
  private final double sharePrice;
  private final double estimatedValue;
  private final double profit;
  private final double percentageReturn;

  /**
   * Creates an estimate.
   *
   * @param shares The number of whole shares the amount buys
   * @param sharePrice The current price of one share
   * @param estimatedValue The estimated value (shares plus leftover cash) after one year
   * @param profit The estimated profit (negative for a loss) in dollars
   * @param percentageReturn The estimated profit as a percentage of the amount invested
   */
  public RoiEstimate(int shares, double sharePrice, double estimatedValue, double profit,
                     double percentageReturn) {
    this.shares = shares;
    this.sharePrice = sharePrice;
    this.estimatedValue = estimatedValue;
    this.profit = profit;
    this.percentageReturn = percentageReturn;
  }

  public int getShares() {
    return shares;
  }

  public double getSharePrice() {
    return sharePrice;
  }

  public double getEstimatedValue() {
    return estimatedValue;
  }

  public double getProfit() {
    return profit;
  }

  public double getPercentageReturn() {
    return percentageReturn;
  }
}
