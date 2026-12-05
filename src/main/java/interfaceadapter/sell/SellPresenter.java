package interfaceadapter.sell;

import java.util.Objects;
import usecase.sell.SellOutputBoundary;
import usecase.sell.SellOutputData;

/**
 * Turns the sell use case's outcome into what the trade ticket shows: the success screen with
 * the realized gain or loss, an error under the form, or nothing at all for a repeated order.
 */
public class SellPresenter implements SellOutputBoundary {

  /** The trade ticket's sell state. */
  private final SellViewModel sellViewModel;

  /**
   * Creates the presenter.
   *
   * @param sellViewModel the trade ticket's sell view model
   * @throws NullPointerException if {@code sellViewModel} is null
   */
  public SellPresenter(SellViewModel sellViewModel) {
    this.sellViewModel = Objects.requireNonNull(sellViewModel, "sellViewModel");
  }

  /**
   * Replaces the ticket's form with the success screen, so the same order can't be sent
   * again from it.
   *
   * @param outputData what was sold, the gain or loss, and the cash afterwards
   */
  @Override
  public void prepareSuccessView(SellOutputData outputData) {
    SellConfirmation confirmation = new SellConfirmation(
        outputData.ticker(),
        outputData.shares(),
        outputData.pricePerShare().toCents(),
        outputData.proceeds().toCents(),
        outputData.commission().toCents(),
        outputData.realizedGain().toCents(),
        outputData.cashAfter().toCents(),
        outputData.sharesLeft());
    sellViewModel.setState(new SellState(null, confirmation));
  }

  /**
   * Keeps the ticket open and shows the reason under the form.
   *
   * @param error a message explaining what went wrong
   */
  @Override
  public void prepareFailView(String error) {
    sellViewModel.setState(new SellState(error, null));
  }

  /**
   * Leaves the ticket as it is. The first request with this order id already reported its
   * own result.
   */
  @Override
  public void prepareAlreadyProcessedView() {
    // Deliberately empty.
  }
}
