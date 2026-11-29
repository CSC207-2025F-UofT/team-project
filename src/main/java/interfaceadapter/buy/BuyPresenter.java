package interfaceadapter.buy;

import java.util.Objects;
import usecase.buy.BuyOutputBoundary;
import usecase.buy.BuyOutputData;

/**
 * Turns the buy use case's outcome into what the trade ticket shows: the success screen, an
 * error under the form, or nothing at all for a repeated order.
 */
public class BuyPresenter implements BuyOutputBoundary {

  /** The trade ticket's state. */
  private final BuyViewModel buyViewModel;

  /**
   * Creates the presenter.
   *
   * @param buyViewModel the trade ticket's view model
   * @throws NullPointerException if {@code buyViewModel} is null
   */
  public BuyPresenter(BuyViewModel buyViewModel) {
    this.buyViewModel = Objects.requireNonNull(buyViewModel, "buyViewModel");
  }

  /**
   * Replaces the ticket's form with the success screen, so the same order can't be sent
   * again from it.
   *
   * @param outputData what was bought, what it cost, and the cash left
   */
  @Override
  public void prepareSuccessView(BuyOutputData outputData) {
    BuyConfirmation confirmation = new BuyConfirmation(
        outputData.ticker(),
        outputData.shares(),
        outputData.pricePerShare().toCents(),
        outputData.commission().toCents(),
        outputData.totalCost().toCents(),
        outputData.cashAfter().toCents());
    buyViewModel.setState(new BuyState(null, confirmation));
  }

  /**
   * Keeps the ticket open and shows the reason under the form.
   *
   * @param error a message explaining what went wrong
   */
  @Override
  public void prepareFailView(String error) {
    buyViewModel.setState(new BuyState(error, null));
  }

  /**
   * Leaves the ticket as it is. The first request with this order id already reported its
   * own result, so showing anything here would only confuse the user, for example an error
   * right after a successful buy.
   */
  @Override
  public void prepareAlreadyProcessedView() {
    // Deliberately empty.
  }
}
