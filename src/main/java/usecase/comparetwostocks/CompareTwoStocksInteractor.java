package usecase.comparetwostocks;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import usecase.shared.roi.RoiCalculator;
import usecase.shared.roi.RoiEstimate;

/**
 * The interactor for the Compare Two Stocks use case. It estimates the one-year return of two
 * stocks with the same amount and history length, so that they can be shown side by side.
 */
public class CompareTwoStocksInteractor implements CompareTwoStocksInputBoundary {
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
      presenter.prepareOptionsFailView("Could not load your watchlist.");
      return;
    }

    // The dropdown lists the watchlist without the stock currently being viewed.
    final List<String> options = new ArrayList<>();
    for (String ticker : watchlist) {
      if (!ticker.equalsIgnoreCase(currentTicker)) {
        options.add(ticker);
      }
    }
    presenter.prepareOptionsView(options);
  }

  @Override
  public void execute(CompareTwoStocksInputData inputData) {
    final String currentTicker = inputData.getCurrentTicker();
    final String otherTicker = inputData.getOtherTicker();
    final double amount = inputData.getAmount();
    final int requestedLength = inputData.getHistoryLength();

    if (otherTicker == null || otherTicker.equalsIgnoreCase(currentTicker)) {
      presenter.prepareFailView("Choose another stock from your watchlist to compare with.");
      return;
    }
    if (!Double.isFinite(amount) || amount <= 0) {
      presenter.prepareFailView("Please enter a positive investment amount.");
      return;
    }
    if (requestedLength <= 0) {
      presenter.prepareFailView("Please select a valid history length.");
      return;
    }

    // Extension 2b: if a stock has less history than requested, use the longest period that
    // both stocks have, by trying shorter history lengths one year at a time.
    for (int length = requestedLength; length >= 1; length--) {
      final List<Double> currentPrices;
      final List<Double> otherPrices;
      try {
        currentPrices = dataAccess.getHistoricalPrices(currentTicker, length);
        otherPrices = dataAccess.getHistoricalPrices(otherTicker, length);
      } catch (RuntimeException exception) {
        // Extension 2a: the data cannot be retrieved.
        presenter.prepareFailView("Price data is unavailable right now. Please try again.");
        return;
      }

      if (hasEnoughData(currentPrices) && hasEnoughData(otherPrices)) {
        compare(inputData, currentPrices, otherPrices, length);
        return;
      }
    }
    presenter.prepareFailView("There is not enough history to compare " + currentTicker
            + " and " + otherTicker + ".");
  }

  private void compare(CompareTwoStocksInputData inputData, List<Double> currentPrices,
                       List<Double> otherPrices, int length) {
    final StockComparison current =
            estimate(inputData.getCurrentTicker(), currentPrices, inputData.getAmount(), length);
    final StockComparison other =
            estimate(inputData.getOtherTicker(), otherPrices, inputData.getAmount(), length);

    for (StockComparison side : List.of(current, other)) {
      if (side.getEstimate().getShares() < 1) {
        presenter.prepareFailView(String.format(
                "Amount must be at least the price of one share of %s ($%.2f).",
                side.getTicker(), side.getEstimate().getSharePrice()));
        return;
      }
    }
    presenter.prepareSuccessView(new CompareTwoStocksOutputData(current, other, length,
            inputData.getHistoryLength()));
  }

  private static StockComparison estimate(String ticker, List<Double> prices, double amount,
                                          int length) {
    final double oldPrice = prices.get(0);
    final double currentPrice = prices.get(prices.size() - 1);
    final RoiEstimate estimate = RoiCalculator.estimate(amount, oldPrice, currentPrice, length);
    return new StockComparison(ticker, estimate);
  }

  /** Whether a price list has at least two valid, positive prices to estimate from. */
  private static boolean hasEnoughData(List<Double> prices) {
    if (prices == null || prices.size() < 2) {
      return false;
    }
    final double first = prices.get(0);
    final double last = prices.get(prices.size() - 1);
    return Double.isFinite(first) && Double.isFinite(last) && first > 0 && last > 0;
  }
}
