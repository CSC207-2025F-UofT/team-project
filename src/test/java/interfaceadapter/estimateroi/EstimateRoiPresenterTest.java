package interfaceadapter.estimateroi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.estimateroi.EstimateRoiOutputData;

/**
 * Tests for {@link EstimateRoiPresenter} and {@link EstimateRoiViewModel}.
 */
class EstimateRoiPresenterTest {
  private final EstimateRoiViewModel viewModel = new EstimateRoiViewModel();
  private final EstimateRoiPresenter presenter = new EstimateRoiPresenter(viewModel);
  private final EstimateRoiOutputData result =
          new EstimateRoiOutputData("AAPL", 1200.0, 10, 110.0, 1210.0, 110.0, 10.0, 1);

  @BeforeEach
  void viewAapl() {
    viewModel.setCurrentTicker("AAPL");
  }

  @Test
  void successShowsResult() {
    presenter.prepareSuccessView(result);

    assertSame(result, viewModel.getState().getResult());
    assertNull(viewModel.getState().getErrorMessage());
  }

  @Test
  void failureKeepsPreviousEstimate() {
    presenter.prepareSuccessView(result);
    presenter.prepareFailView("AAPL", "Not enough historical data available.");

    assertSame(result, viewModel.getState().getResult());
    assertEquals("Not enough historical data available.",
            viewModel.getState().getErrorMessage());
  }

  @Test
  void switchingStocksRemovesEstimateAndError() {
    presenter.prepareSuccessView(result);
    presenter.prepareFailView("AAPL", "Some error");
    viewModel.setCurrentTicker("NVDA");

    assertNull(viewModel.getState().getResult());
    assertNull(viewModel.getState().getErrorMessage());
  }

  @Test
  void switchingStocksNotifiesTheView() {
    final String[] firedProperty = new String[1];
    viewModel.addPropertyChangeListener(event -> firedProperty[0] = event.getPropertyName());
    viewModel.setCurrentTicker("NVDA");

    assertEquals(EstimateRoiViewModel.STATE_PROPERTY, firedProperty[0]);
  }

  @Test
  void lateResultForPreviousStockIsIgnored() {
    viewModel.setCurrentTicker("NVDA");
    presenter.prepareSuccessView(result);

    assertNull(viewModel.getState().getResult());
  }

  @Test
  void failureAfterLateResultDoesNotShowPreviousStock() {
    // The scenario from the review: AAPL's estimate arrives after switching to NVDA, and then
    // NVDA's estimate fails.
    viewModel.setCurrentTicker("NVDA");
    presenter.prepareSuccessView(result);
    presenter.prepareFailView("NVDA", "Unable to retrieve stock data. Please try again.");

    assertNull(viewModel.getState().getResult());
    assertEquals("Unable to retrieve stock data. Please try again.",
            viewModel.getState().getErrorMessage());
  }

  @Test
  void lateFailureForPreviousStockIsIgnored() {
    viewModel.setCurrentTicker("NVDA");
    presenter.prepareFailView("AAPL", "Unable to retrieve stock data. Please try again.");

    assertNull(viewModel.getState().getErrorMessage());
  }
}
