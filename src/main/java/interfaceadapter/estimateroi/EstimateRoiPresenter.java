package interfaceadapter.estimateroi;

import java.util.Objects;
import usecase.estimateroi.EstimateRoiOutputBoundary;
import usecase.estimateroi.EstimateRoiOutputData;

/**
 * Updates the Estimate ROI view model when an estimate finishes.
 */
public class EstimateRoiPresenter implements EstimateRoiOutputBoundary {
  private final EstimateRoiViewModel viewModel;

  /**
   * Creates a presenter for Estimate ROI results.
   *
   * @param viewModel The view model to update with results and errors
   */
  public EstimateRoiPresenter(EstimateRoiViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(EstimateRoiOutputData outputData) {
    // Checking and updating together means the user cannot switch stocks in between.
    synchronized (viewModel) {
      if (isCurrentStock(outputData.getTicker())) {
        viewModel.setState(new EstimateRoiState(outputData, null));
        viewModel.firePropertyChange(EstimateRoiViewModel.STATE_PROPERTY);
      }
    }
  }

  @Override
  public void prepareFailView(String ticker, String errorMessage) {
    synchronized (viewModel) {
      if (isCurrentStock(ticker)) {
        // Keep the previous estimate so that it stays unchanged on screen.
        viewModel.setState(new EstimateRoiState(viewModel.getState().getResult(),
                errorMessage));
        viewModel.firePropertyChange(EstimateRoiViewModel.STATE_PROPERTY);
      }
    }
  }

  /**
   * Checks that a result is for the stock still on screen. An estimate can finish after the user
   * has switched to another stock, and its result must then not be shown for the new stock.
   */
  private boolean isCurrentStock(String ticker) {
    return Objects.equals(ticker, viewModel.getCurrentTicker());
  }
}
