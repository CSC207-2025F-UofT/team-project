package usecase.comparetwostocks;

/**
 * Input boundary for the Compare Two Stocks use case.
 */
public interface CompareTwoStocksInputBoundary {
  /**
   * Compares the estimated one-year return of two stocks.
   *
   * @param inputData The two stocks, the amount, and the history length
   */
  void execute(CompareTwoStocksInputData inputData);

  /**
   * Loads the stocks the user can compare with: the watchlist without the current stock.
   *
   * @param currentTicker The ticker of the stock currently being viewed
   */
  void loadCompareOptions(String currentTicker);
}
