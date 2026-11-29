package usecase.comparetwostocks;

/**
 * The input data for the Compare Two Stocks use case.
 */
public class CompareTwoStocksInputData {
  private final String currentTicker;
  private final String otherTicker;
  private final double amount;
  private final int historyLength;

  /**
   * Creates the input data for a comparison.
   *
   * @param currentTicker The ticker of the stock currently being viewed
   * @param otherTicker The ticker of the stock to compare it with
   * @param amount The dollar amount to invest in each stock
   * @param historyLength How many years of past prices to base the estimates on
   */
  public CompareTwoStocksInputData(String currentTicker, String otherTicker, double amount,
                                   int historyLength) {
    this.currentTicker = currentTicker;
    this.otherTicker = otherTicker;
    this.amount = amount;
    this.historyLength = historyLength;
  }

  public String getCurrentTicker() {
    return currentTicker;
  }

  public String getOtherTicker() {
    return otherTicker;
  }

  public double getAmount() {
    return amount;
  }

  public int getHistoryLength() {
    return historyLength;
  }
}
