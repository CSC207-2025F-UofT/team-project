package usecase.comparetwostocks;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import usecase.shared.roi.RoiCalculator;
import usecase.shared.roi.RoiEstimate;

/**
 * The interactor for the Compare Two Stocks use case. It estimates the one-year return of two
 * stocks with the same amount and history length, so that they can be shown side by side.
 */
public class CompareTwoStocksInteractor implements CompareTwoStocksInputBoundary {
  /** The shortest shared history, in days, that a comparison can be based on. */
  private static final int MIN_SHARED_DAYS = 30;
  /** How long after the requested start the first price may be (weekends, holidays). */
  private static final int START_TOLERANCE_DAYS = 14;
  private static final double DAYS_PER_YEAR = 365.25;
  private final CompareTwoStocksDataAccessInterface dataAccess;
  private final CompareTwoStocksOutputBoundary presenter;

  /**
   * Creates an interactor for the Compare Two Stocks use case.
   *
   * @param dataAccess The source of historical prices and the watchlist
   * @param presenter The output boundary that shows the result
   */
  public CompareTwoStocksInteractor(CompareTwoStocksDataAccessInterface dataAccess,
                                    CompareTwoStocksOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void loadCompareOptions(String currentTicker) {
    final List<String> watchlist;
    try {
      watchlist = dataAccess.getWatchlistTickers();
    } catch (IOException exception) {
      presenter.prepareOptionsFailView(currentTicker, "Could not load your watchlist.");
      return;
    }

    // The dropdown lists the watchlist without the stock currently being viewed.
    final List<String> options = new ArrayList<>();
    for (String ticker : watchlist) {
      if (!ticker.equalsIgnoreCase(currentTicker)) {
        options.add(ticker);
      }
    }
    presenter.prepareOptionsView(currentTicker, options);
  }

  @Override
  public void execute(CompareTwoStocksInputData inputData) {
    final String currentTicker = inputData.getCurrentTicker();
    final String otherTicker = inputData.getOtherTicker();
    final double amount = inputData.getAmount();
    final int requestedLength = inputData.getHistoryLength();

    if (otherTicker == null || otherTicker.equalsIgnoreCase(currentTicker)) {
      presenter.prepareFailView(inputData,
              "Choose another stock from your watchlist to compare with.");
      return;
    }
    if (!Double.isFinite(amount) || amount <= 0) {
      presenter.prepareFailView(inputData, "Please enter a positive investment amount.");
      return;
    }
    if (requestedLength <= 0) {
      presenter.prepareFailView(inputData, "Please select a valid history length.");
      return;
    }

    final NavigableMap<LocalDate, Double> currentPrices;
    final NavigableMap<LocalDate, Double> otherPrices;
    try {
      currentPrices = dataAccess.getDailyPrices(currentTicker, requestedLength);
      otherPrices = dataAccess.getDailyPrices(otherTicker, requestedLength);
    } catch (RuntimeException exception) {
      // Extension 2a: the data cannot be retrieved.
      presenter.prepareFailView(inputData,
              "Price data is unavailable right now. Please try again.");
      return;
    }

    final String notEnoughHistory = "There is not enough history to compare " + currentTicker
            + " and " + otherTicker + ".";
    if (currentPrices.isEmpty() || otherPrices.isEmpty()) {
      presenter.prepareFailView(inputData, notEnoughHistory);
      return;
    }

    // Extension 2b: if a stock has less history than requested, both stocks are compared over
    // the period they both have prices for.
    final LocalDate startDate = later(currentPrices.firstKey(), otherPrices.firstKey());
    final LocalDate endDate = earlier(currentPrices.lastKey(), otherPrices.lastKey());
    if (ChronoUnit.DAYS.between(startDate, endDate) < MIN_SHARED_DAYS) {
      presenter.prepareFailView(inputData, notEnoughHistory);
      return;
    }

    final boolean shortened = startDate.isAfter(
            endDate.minusYears(requestedLength).plusDays(START_TOLERANCE_DAYS));
    // The full history counts as exactly the requested years, as in the Estimate ROI use case,
    // so that both panels show the same estimate for the current stock.
    final double years = shortened
            ? ChronoUnit.DAYS.between(startDate, endDate) / DAYS_PER_YEAR : requestedLength;

    final StockComparison current =
            estimate(currentTicker, currentPrices, startDate, endDate, amount, years);
    final StockComparison other =
            estimate(otherTicker, otherPrices, startDate, endDate, amount, years);
    if (current == null || other == null) {
      presenter.prepareFailView(inputData, notEnoughHistory);
      return;
    }

    for (StockComparison side : List.of(current, other)) {
      if (side.getEstimate().getShares() < 1) {
        presenter.prepareFailView(inputData, String.format(
                "Amount must be at least the price of one share of %s ($%.2f).",
                side.getTicker(), side.getEstimate().getSharePrice()));
        return;
      }
    }
    presenter.prepareSuccessView(new CompareTwoStocksOutputData(current, other, amount,
            startDate, endDate, requestedLength, shortened));
  }

  /**
   * Estimates one stock's return over the shared period.
   *
   * @return The estimate, or null if the stock's prices over the period are not valid
   */
  private static StockComparison estimate(String ticker, NavigableMap<LocalDate, Double> prices,
                                          LocalDate startDate, LocalDate endDate, double amount,
                                          double years) {
    final double oldPrice = prices.ceilingEntry(startDate).getValue();
    final double currentPrice = prices.floorEntry(endDate).getValue();
    if (!Double.isFinite(oldPrice) || !Double.isFinite(currentPrice)
            || oldPrice <= 0 || currentPrice <= 0) {
      return null;
    }
    final RoiEstimate estimate = RoiCalculator.estimate(amount, oldPrice, currentPrice, years);
    return new StockComparison(ticker, estimate);
  }

  private static LocalDate later(LocalDate first, LocalDate second) {
    return first.isAfter(second) ? first : second;
  }

  private static LocalDate earlier(LocalDate first, LocalDate second) {
    return first.isBefore(second) ? first : second;
  }
}
