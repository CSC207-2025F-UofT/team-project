package interfaceadapter.comparetwostocks;

import java.util.List;
import java.util.Objects;
import usecase.comparetwostocks.CompareTwoStocksInputData;
import usecase.comparetwostocks.CompareTwoStocksOutputBoundary;
import usecase.comparetwostocks.CompareTwoStocksOutputData;

/**
 * Updates the Compare Two Stocks view model.
 */
public class CompareTwoStocksPresenter implements CompareTwoStocksOutputBoundary {
  private final CompareTwoStocksViewModel viewModel;

  /**
   * Creates a presenter for Compare Two Stocks results.
   *
   * @param viewModel The view model to update with results and errors
   */
  public CompareTwoStocksPresenter(CompareTwoStocksViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CompareTwoStocksOutputData outputData) {
    // Checking and updating together means the user cannot switch stocks in between.
    synchronized (viewModel) {
      if (isCurrent(outputData.getCurrent().getTicker(), outputData.getAmount(),
              outputData.getRequestedHistoryLength())) {
        showResult(outputData, null);
      }
    }
  }

  @Override
  public void prepareFailView(CompareTwoStocksInputData inputData, String errorMessage) {
    synchronized (viewModel) {
      if (isCurrent(inputData.getCurrentTicker(), inputData.getAmount(),
              inputData.getHistoryLength())) {
        // Extension 2a: no comparison is shown when it fails.
        showResult(null, errorMessage);
      }
    }
  }

  @Override
  public void prepareOptionsView(String currentTicker, List<String> tickers) {
    synchronized (viewModel) {
      if (Objects.equals(currentTicker, viewModel.getCurrentTicker())) {
        showOptions(tickers, null);
      }
    }
  }

  @Override
  public void prepareOptionsFailView(String currentTicker, String errorMessage) {
    synchronized (viewModel) {
      if (Objects.equals(currentTicker, viewModel.getCurrentTicker())) {
        showOptions(List.of(), errorMessage);
      }
    }
  }

  /**
   * Checks that a comparison is for the stock and estimate still on screen. A comparison can
   * finish after the user has switched stocks or made a new estimate, and must then not be shown.
   */
  private boolean isCurrent(String currentTicker, double amount, int historyYears) {
    return Objects.equals(currentTicker, viewModel.getCurrentTicker())
            && Objects.equals(amount, viewModel.getAmount())
            && Objects.equals(historyYears, viewModel.getHistoryYears());
  }

  private void showResult(CompareTwoStocksOutputData result, String errorMessage) {
    final CompareTwoStocksState current = viewModel.getState();
    viewModel.setState(new CompareTwoStocksState(current.getOptions(),
            current.getOptionsErrorMessage(), result, errorMessage));
    viewModel.firePropertyChange(CompareTwoStocksViewModel.RESULT_PROPERTY);
  }

  private void showOptions(List<String> tickers, String errorMessage) {
    final CompareTwoStocksState current = viewModel.getState();
    viewModel.setState(new CompareTwoStocksState(tickers, errorMessage, current.getResult(),
            current.getErrorMessage()));
    viewModel.firePropertyChange(CompareTwoStocksViewModel.OPTIONS_PROPERTY);
  }
}
