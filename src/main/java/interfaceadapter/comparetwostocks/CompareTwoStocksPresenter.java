package interfaceadapter.comparetwostocks;

import java.util.List;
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
    showResult(outputData, null);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    // Extension 2a: no comparison is shown when it fails.
    showResult(null, errorMessage);
  }

  @Override
  public void prepareOptionsView(List<String> tickers) {
    showOptions(tickers, null);
  }

  @Override
  public void prepareOptionsFailView(String errorMessage) {
    showOptions(List.of(), errorMessage);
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
