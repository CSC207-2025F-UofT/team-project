package usecase.comparetwostocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CompareTwoStocksInteractor}.
 */
class CompareTwoStocksInteractorTest {
  private static final double DELTA = 1e-6;
  /** The most recent trading day in the tests. */
  private static final LocalDate END = LocalDate.of(2026, 11, 27);
  private static final LocalDate YEAR_AGO = END.minusYears(1);
  private static final LocalDate SIX_MONTHS_AGO = END.minusMonths(6);

  /** A fake data access object with prepared prices per ticker. */
  private static class FakeDataAccess implements CompareTwoStocksDataAccessInterface {
    private final Map<String, NavigableMap<LocalDate, Double>> prices = new HashMap<>();
    private List<String> watchlist = List.of();
    private boolean watchlistFails;
    private String failingTicker;

    /** Stores prices given as date, price, date, price, ... */
    void put(String ticker, Object... datesAndPrices) {
      final NavigableMap<LocalDate, Double> map = new TreeMap<>();
      for (int i = 0; i < datesAndPrices.length; i += 2) {
        map.put((LocalDate) datesAndPrices[i], (Double) datesAndPrices[i + 1]);
      }
      prices.put(ticker, map);
    }

    @Override
    public NavigableMap<LocalDate, Double> getDailyPrices(String ticker, int historyLength) {
      if (ticker.equals(failingTicker)) {
        throw new IllegalStateException("API unavailable");
      }
      return prices.getOrDefault(ticker, new TreeMap<>());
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
    public void prepareFailView(CompareTwoStocksInputData inputData, String errorMessage) {
      error = errorMessage;
    }

    @Override
    public void prepareOptionsView(String currentTicker, List<String> tickers) {
      options = tickers;
    }

    @Override
    public void prepareOptionsFailView(String currentTicker, String errorMessage) {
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
    dataAccess.put("NVDA", YEAR_AGO, 100.0, END, 110.0);
    dataAccess.put("AAPL", YEAR_AGO, 200.0, END, 180.0);
    compare(1000, 1);

    assertNull(presenter.error);
    assertEquals("NVDA", presenter.success.getCurrent().getTicker());
    assertEquals("AAPL", presenter.success.getOther().getTicker());
    // NVDA: 9 shares at $110, +10% -> +$99. AAPL: 5 shares at $180, -10% -> -$90.
    assertEquals(99.0, presenter.success.getCurrent().getEstimate().getProfit(), DELTA);
    assertEquals(-90.0, presenter.success.getOther().getEstimate().getProfit(), DELTA);
    assertEquals(YEAR_AGO, presenter.success.getStartDate());
    assertEquals(END, presenter.success.getEndDate());
    assertEquals(1000, presenter.success.getAmount(), DELTA);
    assertFalse(presenter.success.isHistoryShortened());
  }

  @Test
  void firstTradingDayShortlyAfterStartStillCountsAsFullHistory() {
    // The year often starts on a weekend or holiday, so the first price is a few days later.
    dataAccess.put("NVDA", YEAR_AGO.plusDays(3), 100.0, END, 110.0);
    dataAccess.put("AAPL", YEAR_AGO.plusDays(3), 200.0, END, 180.0);
    compare(1000, 1);

    assertFalse(presenter.success.isHistoryShortened());
    // Treated as exactly 1 year, as in the Estimate ROI use case.
    assertEquals(99.0, presenter.success.getCurrent().getEstimate().getProfit(), DELTA);
  }

  @Test
  void stocksAreComparedOverTheHistoryTheyShare() {
    // Extension 2b: OLD has a year of history and NEW only six months, so both are compared
    // over the last six months.
    dataAccess.put("OLD", YEAR_AGO, 50.0, SIX_MONTHS_AGO, 80.0, END, 100.0);
    dataAccess.put("NEW", SIX_MONTHS_AGO, 100.0, END, 110.0);
    interactor.execute(new CompareTwoStocksInputData("OLD", "NEW", 1000, 1));

    assertNull(presenter.error);
    assertTrue(presenter.success.isHistoryShortened());
    assertEquals(SIX_MONTHS_AGO, presenter.success.getStartDate());
    assertEquals(1, presenter.success.getRequestedHistoryLength());

    // OLD grew from $80 to $100 over the six months (not from $50 a year ago), and that growth
    // is turned into a yearly rate. 10 shares at $100.
    final double years = ChronoUnit.DAYS.between(SIX_MONTHS_AGO, END) / 365.25;
    final double expectedProfit = 10 * 100 * (Math.pow(100.0 / 80.0, 1 / years) - 1);
    assertEquals(expectedProfit, presenter.success.getCurrent().getEstimate().getProfit(),
            DELTA);
  }

  @Test
  void tooLittleSharedHistoryIsReported() {
    dataAccess.put("NVDA", YEAR_AGO, 100.0, END, 110.0);
    dataAccess.put("AAPL", END.minusDays(10), 200.0, END, 180.0);
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("There is not enough history to compare NVDA and AAPL.", presenter.error);
  }

  @Test
  void noHistoryIsReported() {
    dataAccess.put("NVDA", YEAR_AGO, 100.0, END, 110.0);
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("There is not enough history to compare NVDA and AAPL.", presenter.error);
  }

  @Test
  void unavailableDataAsksUserToTryAgain() {
    // Extension 2a.
    dataAccess.put("NVDA", YEAR_AGO, 100.0, END, 110.0);
    dataAccess.failingTicker = "AAPL";
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("Price data is unavailable right now. Please try again.", presenter.error);
  }

  @Test
  void amountBelowOneShareOfEitherStockIsRejected() {
    dataAccess.put("NVDA", YEAR_AGO, 100.0, END, 110.0);
    dataAccess.put("AAPL", YEAR_AGO, 500.0, END, 600.0);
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
  void invalidHistoryLengthIsRejected() {
    compare(1000, 0);

    assertNull(presenter.success);
    assertEquals("Please select a valid history length.", presenter.error);
  }

  @Test
  void invalidPricesAreReported() {
    // A price of zero cannot be used to work out a growth rate.
    dataAccess.put("NVDA", YEAR_AGO, 0.0, END, 110.0);
    dataAccess.put("AAPL", YEAR_AGO, 200.0, END, 180.0);
    compare(1000, 1);

    assertNull(presenter.success);
    assertEquals("There is not enough history to compare NVDA and AAPL.", presenter.error);
  }

  @Test
  void currentStockWithShorterHistoryLimitsThePeriod() {
    // Extension 2b, the other way round: the stock being viewed starts later and its latest
    // price is a day older, so the shared period is set by it on both ends.
    final LocalDate dayBefore = END.minusDays(1);
    dataAccess.put("NVDA", SIX_MONTHS_AGO, 100.0, dayBefore, 110.0);
    dataAccess.put("AAPL", YEAR_AGO, 50.0, SIX_MONTHS_AGO, 80.0, dayBefore, 90.0, END, 100.0);
    compare(1000, 1);

    assertNull(presenter.error);
    assertTrue(presenter.success.isHistoryShortened());
    assertEquals(SIX_MONTHS_AGO, presenter.success.getStartDate());
    assertEquals(dayBefore, presenter.success.getEndDate());
    // AAPL is measured over the same days: $80 six months ago to $90 the day before.
    assertEquals(90.0, presenter.success.getOther().getEstimate().getSharePrice(), DELTA);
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
