package usecase.estimateroi;

import java.util.List;
import usecase.shared.roi.RoiCalculator;
import usecase.shared.roi.RoiEstimate;

/**
 * The interactor for the Estimate ROI use case. It buys as many whole shares as the amount allows
 * at the current price, and estimates their value after one year by assuming the stock keeps
 * growing at its average yearly rate over the chosen history.
 */
public class EstimateRoiInteractor implements EstimateRoiInputBoundary {
  private final EstimateRoiDataAccessInterface dataAccess;
  private final EstimateRoiOutputBoundary presenter;

  /**
   * Creates an interactor for the Estimate ROI use case.
   *
   * @param dataAccess The source of historical prices
   * @param presenter The output boundary that shows the result
   */
  public EstimateRoiInteractor(EstimateRoiDataAccessInterface dataAccess,
                               EstimateRoiOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(EstimateRoiInputData inputData) {
    final String ticker = inputData.getTicker();
    final double amount = inputData.getAmount();
    final int historyLength = inputData.getHistoryLength();

    if (!Double.isFinite(amount) || amount <= 0) {
      presenter.prepareFailView(ticker, "Please enter a positive investment amount.");
      return;
    }
    if (historyLength <= 0) {
      presenter.prepareFailView(ticker, "Please select a valid history length.");
      return;
    }

    final List<Double> prices;
    try {
      prices = dataAccess.getHistoricalPrices(ticker, historyLength);
    } catch (RuntimeException exception) {
      presenter.prepareFailView(ticker, "Unable to retrieve stock data. Please try again.");
      return;
    }

    if (prices == null || prices.size() < 2) {
      presenter.prepareFailView(ticker, "Not enough historical data available.");
      return;
    }

    final double oldPrice = prices.get(0);
    final double currentPrice = prices.get(prices.size() - 1);
    if (!Double.isFinite(oldPrice) || !Double.isFinite(currentPrice)
            || oldPrice <= 0 || currentPrice <= 0) {
      presenter.prepareFailView(ticker, "Invalid stock prices.");
      return;
    }

    // Only whole shares can be bought, as in the Set Risk Profile use case.
    final RoiEstimate estimate =
            RoiCalculator.estimate(amount, oldPrice, currentPrice, historyLength);
    if (estimate.getShares() < 1) {
      presenter.prepareFailView(ticker, String.format(
              "Amount must be at least the price of one share ($%.2f).", currentPrice));
      return;
    }

    presenter.prepareSuccessView(new EstimateRoiOutputData(ticker, amount, estimate.getShares(),
            estimate.getSharePrice(), estimate.getEstimatedValue(), estimate.getProfit(),
            estimate.getPercentageReturn(), historyLength));
  }
}
