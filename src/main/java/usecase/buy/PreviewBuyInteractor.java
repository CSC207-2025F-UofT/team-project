package usecase.buy;

import entity.CommissionPolicy;
import entity.Money;
import entity.Quote;
import java.util.Locale;
import java.util.Objects;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * Prices the order on the trade ticket, so the user sees the fee and the estimated total
 * before clicking "Buy", or the estimated proceeds before clicking "Sell". It uses the same
 * commission policy as {@link BuyInteractor} and the sell use case, so the fee shown is the
 * fee charged.
 */
public class PreviewBuyInteractor implements PreviewBuyInputBoundary {

  private final StockDataGateway stockData;
  private final CommissionPolicy commissionPolicy;
  private final PreviewBuyOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param stockData gives the stock's current price
   * @param commissionPolicy decides the fee
   * @param presenter receives the preview
   * @throws NullPointerException if any argument is null
   */
  public PreviewBuyInteractor(
      StockDataGateway stockData,
      CommissionPolicy commissionPolicy,
      PreviewBuyOutputBoundary presenter) {
    this.stockData = Objects.requireNonNull(stockData, "stockData");
    this.commissionPolicy = Objects.requireNonNull(commissionPolicy, "commissionPolicy");
    this.presenter = Objects.requireNonNull(presenter, "presenter");
  }

  @Override
  public void execute(PreviewBuyInputData inputData) {
    String ticker = inputData.ticker() == null
        ? "" : inputData.ticker().strip().toUpperCase(Locale.ROOT);
    long shares = inputData.amount();
    if (ticker.isEmpty() || shares <= 0 || shares > Integer.MAX_VALUE) {
      presenter.prepareNoPreviewView();
      return;
    }
    Quote quote;
    try {
      quote = stockData.getQuote(ticker);
    } catch (StockDataUnavailableException e) {
      presenter.prepareNoPreviewView();
      return;
    }
    Money price = quote.price();
    Money commission = commissionPolicy.commissionFor(shares, price);
    Money sharesValue = price.multiply(Math.toIntExact(shares));
    presenter.preparePreviewView(new PreviewBuyOutputData(
        ticker, shares, price, commission, sharesValue.add(commission),
        sharesValue.subtract(commission)));
  }
}
