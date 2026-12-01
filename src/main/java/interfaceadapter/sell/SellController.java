package interfaceadapter.sell;

import java.util.Objects;
import usecase.sell.SellInputBoundary;
import usecase.sell.SellInputData;

/**
 * Turns the trade ticket's "Sell" click into a call to the sell use case.
 */
public class SellController {

  /** The sell use case. */
  private final SellInputBoundary sellInteractor;

  /**
   * Creates the controller.
   *
   * @param sellInteractor the sell use case to call
   * @throws NullPointerException if {@code sellInteractor} is null
   */
  public SellController(SellInputBoundary sellInteractor) {
    this.sellInteractor = Objects.requireNonNull(sellInteractor, "sellInteractor");
  }

  /**
   * Tries to sell shares with what the user entered on the trade ticket.
   *
   * @param orderId the ticket's order id, reused by every click until the order changes
   * @param ticker the stock symbol on the ticket
   * @param amount the number of whole shares in the quantity field
   */
  public void execute(String orderId, String ticker, long amount) {
    sellInteractor.execute(new SellInputData(orderId, ticker, amount));
  }
}
