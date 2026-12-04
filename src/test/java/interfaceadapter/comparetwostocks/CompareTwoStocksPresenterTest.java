package interfaceadapter.comparetwostocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.comparetwostocks.CompareTwoStocksInputData;
import usecase.comparetwostocks.CompareTwoStocksOutputData;
import usecase.comparetwostocks.StockComparison;
import usecase.shared.roi.RoiEstimate;

/**
 * Tests for {@link CompareTwoStocksPresenter} and {@link CompareTwoStocksViewModel}.
 */
class CompareTwoStocksPresenterTest {
  private static final LocalDate END = LocalDate.of(2026, 11, 27);
  private static final String ERROR = "Price data is unavailable right now. Please try again.";

  private final CompareTwoStocksViewModel viewModel = new CompareTwoStocksViewModel();
  private final CompareTwoStocksPresenter presenter = new CompareTwoStocksPresenter(viewModel);

  @BeforeEach
  void viewNvdaWithEstimate() {
    viewModel.setParameters("NVDA", 1000.0, 1);
  }

  /** A comparison of NVDA and AAPL with the given amount and history length. */
  private static CompareTwoStocksOutputData result(double amount, int years) {
    final RoiEstimate estimate = new RoiEstimate(9, 110.0, 1099.0, 99.0, 9.9);
    return new CompareTwoStocksOutputData(new StockComparison("NVDA", estimate),
            new StockComparison("AAPL", estimate), amount, END.minusYears(years), END, years,
            false);
  }

  private static CompareTwoStocksInputData request(String ticker, double amount, int years) {
    return new CompareTwoStocksInputData(ticker, "AAPL", amount, years);
  }

  @Test
  void successShowsComparison() {
    final CompareTwoStocksOutputData result = result(1000, 1);
    presenter.prepareSuccessView(result);

    assertSame(result, viewModel.getState().getResult());
    assertNull(viewModel.getState().getErrorMessage());
  }

  @Test
  void failureShowsErrorWithoutComparison() {
    presenter.prepareSuccessView(result(1000, 1));
    presenter.prepareFailView(request("NVDA", 1000, 1), ERROR);

    assertNull(viewModel.getState().getResult());
    assertEquals(ERROR, viewModel.getState().getErrorMessage());
  }

  @Test
  void lateComparisonForPreviousStockIsIgnored() {
    viewModel.setParameters("MSFT", 1000.0, 1);
    presenter.prepareSuccessView(result(1000, 1));

    assertNull(viewModel.getState().getResult());
  }

  @Test
  void comparisonFinishingAfterSwitchingStocksIsDropped() {
    // The scenario from the review: AAPL is compared with MSFT, and the user switches to NVDA
    // while the comparison is still loading.
    viewModel.setParameters("AAPL", 1000.0, 1);
    final RoiEstimate estimate = new RoiEstimate(5, 180.0, 1050.0, 50.0, 5.0);
    final CompareTwoStocksOutputData aaplVsMsft = new CompareTwoStocksOutputData(
            new StockComparison("AAPL", estimate), new StockComparison("MSFT", estimate),
            1000, END.minusYears(1), END, 1, false);
    viewModel.setParameters("NVDA", null, null);
    presenter.prepareSuccessView(aaplVsMsft);

    assertNull(viewModel.getState().getResult());
    assertNull(viewModel.getState().getErrorMessage());
  }

  @Test
  void lateComparisonForPreviousEstimateIsIgnored() {
    viewModel.setParameters("NVDA", 2000.0, 2);
    presenter.prepareSuccessView(result(1000, 1));

    assertNull(viewModel.getState().getResult());
  }

  @Test
  void lateFailureForPreviousStockIsIgnored() {
    viewModel.setParameters("MSFT", 1000.0, 1);
    presenter.prepareFailView(request("NVDA", 1000, 1), ERROR);

    assertNull(viewModel.getState().getErrorMessage());
  }

  @Test
  void shortenedHistoryResultIsStillShown() {
    // Extension 2b: the comparison uses 6 months although 2 years were requested.
    viewModel.setParameters("NVDA", 1000.0, 2);
    final RoiEstimate estimate = new RoiEstimate(9, 110.0, 1099.0, 99.0, 9.9);
    final CompareTwoStocksOutputData result = new CompareTwoStocksOutputData(
            new StockComparison("NVDA", estimate), new StockComparison("AAPL", estimate),
            1000, END.minusMonths(6), END, 2, true);
    presenter.prepareSuccessView(result);

    assertSame(result, viewModel.getState().getResult());
  }

  @Test
  void optionsForCurrentStockAreShown() {
    presenter.prepareOptionsView("NVDA", List.of("AAPL", "MSFT"));

    assertEquals(List.of("AAPL", "MSFT"), viewModel.getState().getOptions());
  }

  @Test
  void lateOptionsForPreviousStockAreIgnored() {
    viewModel.setParameters("AAPL", null, null);
    // These options were loaded for NVDA, so they include AAPL itself.
    presenter.prepareOptionsView("NVDA", List.of("AAPL", "MSFT"));

    assertEquals(List.of(), viewModel.getState().getOptions());
  }

  @Test
  void switchingStocksRemovesComparisonAndError() {
    presenter.prepareFailView(request("NVDA", 1000, 1), ERROR);
    viewModel.setParameters("AAPL", null, null);

    assertNull(viewModel.getState().getResult());
    assertNull(viewModel.getState().getErrorMessage());
  }
}
