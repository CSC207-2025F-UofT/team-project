package usecase.comparetwostocks;

import java.util.List;

/**
 * Output boundary for the Compare Two Stocks use case.
 */
public interface CompareTwoStocksOutputBoundary {
  /**
   * Shows a successful comparison.
   *
   * @param outputData Both stocks' estimates and the history length used
   */
  void prepareSuccessView(CompareTwoStocksOutputData outputData);

  /**
   * Shows why a comparison could not be produced.
   *
   * @param inputData The comparison that was requested
   * @param errorMessage A message explaining the problem to the user
   */
  void prepareFailView(CompareTwoStocksInputData inputData, String errorMessage);

  /**
   * Shows the stocks the user can compare with.
   *
   * @param currentTicker The stock being viewed when the options were requested
   * @param tickers The watchlist tickers, without the stock currently being viewed
   */
  void prepareOptionsView(String currentTicker, List<String> tickers);

  /**
   * Shows why the stocks to compare with could not be loaded.
   *
   * @param currentTicker The stock being viewed when the options were requested
   * @param errorMessage A message explaining the problem to the user
   */
  void prepareOptionsFailView(String currentTicker, String errorMessage);
}
