package usecase.comparetwostocks;

/**
 * The output data for the Compare Two Stocks use case.
 */
public class CompareTwoStocksOutputData {
  private final StockComparison current;
  private final StockComparison other;
  private final int historyLength;
  private final int requestedHistoryLength;

  /**
   * Creates the output data for a successful comparison.
   *
   * @param current The stock currently being viewed
   * @param other The stock it is compared with
   * @param historyLength How many years of history the comparison is actually based on
   * @param requestedHistoryLength How many years of history the user asked for
   */
  public CompareTwoStocksOutputData(StockComparison current, StockComparison other,
                                    int historyLength, int requestedHistoryLength) {
    this.current = current;
    this.other = other;
    this.historyLength = historyLength;
    this.requestedHistoryLength = requestedHistoryLength;
  }

  public StockComparison getCurrent() {
    return current;
  }

  public StockComparison getOther() {
    return other;
  }

  public int getHistoryLength() {
    return historyLength;
  }

  public int getRequestedHistoryLength() {
    return requestedHistoryLength;
  }

  /**
   * Returns whether a shorter history than requested was used, because one of the stocks does
   * not have enough history.
   *
   * @return true if the comparison uses less history than the user asked for
   */
  public boolean isHistoryShortened() {
    return historyLength < requestedHistoryLength;
  }
}
