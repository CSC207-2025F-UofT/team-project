package usecase.comparetwostocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CompareTwoStocksInteractor}.
 */
class CompareTwoStocksInteractorTest {
  private static final double DELTA = 1e-6;

  /** A fake data access object with prepared prices per ticker and history length. */
  private static class FakeDataAccess implements CompareTwoStocksDataAccessInterface {
    private final Map<String, List<Double>> prices = new HashMap<>();
    private List<String> watchlist = List.of();
    private boolean watchlistFails;
    private String failingTicker;

    void put(String ticker, int years, List<Double> values) {
      prices.put(ticker + ":" + years, values);
    }

    @Override
    public List<Double> getHistoricalPrices(String ticker, int historyLength) {
      if (ticker.equals(failingTicker)) {
        throw new IllegalStateException("API unavailable");
      }
      return prices.getOrDefault(ticker + ":" + historyLength, List.of());
    }

    @Override
    public List<String> getWatchlistTickers() throws IOException {
      if (watchlistFails) {
        throw new IOException("Cannot read file");
      }
      return watchlist;
    }
  }

  /** A fake presenter that records what the interactor sent it. */
  private static class FakePresenter implements CompareTwoStocksOutputBoundary {
    private CompareTwoStocksOutputData success;
    private String error;
    private List<String> options;
    private String optionsError;

    @Override
    public void prepareSuccessView(CompareTwoStocksOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }

    @Override
    public void prepareOptionsView(List<String> tickers) {
      options = tickers;
    }

    @Override
    public void prepareOptionsFailView(String errorMessage) {
      optionsError = errorMessage;
    }
  }

  private final FakeDataAccess dataAccess = new FakeDataAccess();
  private final FakePresenter presenter = new FakePresenter();
  private final CompareTwoStocksInteractor interactor =
          new CompareTwoStocksInteractor(dataAccess, presenter);

  private void compare(double amount, int years) {
    interactor.execute(new CompareTwoStocksInputData("NVDA", "AAPL", amount, years));
  }

  @Test
  void bothStocksAreEstimatedWithTheSameAmount() {
    dataAccess.put("NVDA", 1, List.of(100.0, 110.0));
    dataAccess.put("AAPL", 1, List.of(200.0, 180.0));
    compare(1000, 1);

    assertNull(presenter.error);
    assertEquals("NVDA", presenter.success.getCurrent().getTicker());
    assertEquals("AAPL", presenter.success.getOther().getTicker());
    // NVDA: 9 shares at $110, +10% -> +$99. AAPL: 5 shares at $180, -10% -> -$90.
    assertEquals(99.0, presenter.success.getCurrent().getEstimate().getProfit(), DELTA);
    assertEquals(-90.0, presenter.success.getOther().getEstimate().getProfit(), DELTA);
    assertEquals(1, presenter.success.getHistoryLength());
    assertFalse(presenter.success.isHistoryShortened());
  }

  @Test
  void shorterHistoryOfOneStockIsUsedForBoth() {
    // Extension 2b: AAPL only has 1 year of history, so both are compared over 1 year.
    dataAccess.put("NVDA", 2, List.of(50.0, 100.0));
    dataAccess.put("NVDA", 1, List.of(80.0, 100.0));
    dataAccess.put("AAPL", 1, List.of(100.0, 110.0));
    compare(1000, 2);

    assertEquals(1, presenter.success.getHistoryLength());
    assertEquals(2, presenter.success.getRequestedHistoryLength());
    assertTrue(presenter.success.isHistoryShortened());
    // NVDA's 1-year history is used: 10 shares at $100, +25% -> +$250.
    assertEquals(250.0, presenter.success.getCurrent().getEstimate().getProfit(), DELTA);
  }

  @Test
  void noCommonHistoryIsReported() {
    dataAccess.put("NVDA", 1, List.of(100.0, 110.0));
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("There is not enough history to compare NVDA and AAPL.", presenter.error);
  }

  @Test
  void unavailableDataAsksUserToTryAgain() {
    // Extension 2a.
    dataAccess.put("NVDA", 1, List.of(100.0, 110.0));
    dataAccess.failingTicker = "AAPL";
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("Price data is unavailable right now. Please try again.", presenter.error);
  }

  @Test
  void amountBelowOneShareOfEitherStockIsRejected() {
    dataAccess.put("NVDA", 1, List.of(100.0, 110.0));
    dataAccess.put("AAPL", 1, List.of(500.0, 600.0));
    compare(300, 1);

    assertNull(presenter.success);
    assertEquals("Amount must be at least the price of one share of AAPL ($600.00).",
            presenter.error);
  }

  @Test
  void comparingWithItselfIsRejected() {
    interactor.execute(new CompareTwoStocksInputData("NVDA", "nvda", 1000, 1));

    assertEquals("Choose another stock from your watchlist to compare with.", presenter.error);
  }

  @Test
  void missingOtherStockIsRejected() {
    interactor.execute(new CompareTwoStocksInputData("NVDA", null, 1000, 1));

    assertEquals("Choose another stock from your watchlist to compare with.", presenter.error);
  }

  @Test
  void negativeAmountIsRejected() {
    compare(-5, 1);

    assertEquals("Please enter a positive investment amount.", presenter.error);
  }

  @Test
  void optionsAreWatchlistWithoutCurrentStock() {
    dataAccess.watchlist = List.of("NVDA", "AAPL", "MSFT");
    interactor.loadCompareOptions("nvda");

    assertEquals(List.of("AAPL", "MSFT"), presenter.options);
  }

  @Test
  void unreadableWatchlistIsReported() {
    dataAccess.watchlistFails = true;
    interactor.loadCompareOptions("NVDA");

    assertNull(presenter.options);
    assertEquals("Could not load your watchlist.", presenter.optionsError);
  }
}
