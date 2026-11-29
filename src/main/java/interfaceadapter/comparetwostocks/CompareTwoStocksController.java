package interfaceadapter.comparetwostocks;

import usecase.comparetwostocks.CompareTwoStocksInputBoundary;
import usecase.comparetwostocks.CompareTwoStocksInputData;

/**
 * The controller for the Compare Two Stocks use case.
 */
public class CompareTwoStocksController {
  private final CompareTwoStocksInputBoundary interactor;

  /**
   * Creates a controller for the Compare Two Stocks use case.
   *
   * @param interactor The input boundary that produces the comparison
   */
  public CompareTwoStocksController(CompareTwoStocksInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Requests a comparison of two stocks.
   *
   * @param currentTicker The ticker of the stock currently being viewed
   * @param otherTicker The ticker of the stock to compare it with
   * @param amount The dollar amount to invest in each stock
   * @param historyYears How many years of past prices to base the estimates on
   */
  public void execute(String currentTicker, String otherTicker, double amount,
                      int historyYears) {
    interactor.execute(new CompareTwoStocksInputData(currentTicker, otherTicker, amount,
            historyYears));
  }

  /**
   * Requests the stocks that the current stock can be compared with.
   *
   * @param currentTicker The ticker of the stock currently being viewed
   */
  public void loadOptions(String currentTicker) {
    interactor.loadCompareOptions(currentTicker);
  }
}
