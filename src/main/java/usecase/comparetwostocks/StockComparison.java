package usecase.comparetwostocks;

import usecase.shared.roi.RoiEstimate;

/**
 * One stock's side of a comparison: its ticker and its estimated return.
 */
public class StockComparison {
  private final String ticker;
  private final RoiEstimate estimate;

  /**
   * Creates one side of a comparison.
   *
   * @param ticker The ticker of the stock
   * @param estimate The estimated one-year return of the stock
   */
  public StockComparison(String ticker, RoiEstimate estimate) {
    this.ticker = ticker;
    this.estimate = estimate;
  }

  public String getTicker() {
    return ticker;
  }

  public RoiEstimate getEstimate() {
    return estimate;
  }
}
