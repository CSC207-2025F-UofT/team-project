package interfaceadapter.buy;

import java.util.Objects;
import usecase.buy.BuyInputBoundary;
import usecase.buy.BuyInputData;

/**
 * Turns the trade ticket's "Buy" click into a call to the buy use case.
 */
public class BuyController {

  /** The buy use case. */
  private final BuyInputBoundary buyInteractor;

  /**
   * Creates the controller.
   *
   * @param buyInteractor the buy use case to call
   * @throws NullPointerException if {@code buyInteractor} is null
   */
  public BuyController(BuyInputBoundary buyInteractor) {
    this.buyInteractor = Objects.requireNonNull(buyInteractor, "buyInteractor");
  }

  /**
   * Tries to buy shares with what the user entered on the trade ticket.
   *
   * @param orderId the ticket's order id, reused by every click until a field changes
   * @param ticker the stock symbol on the ticket
   * @param amount the number of whole shares in the quantity field
   */
  public void execute(String orderId, String ticker, long amount) {
    buyInteractor.execute(new BuyInputData(orderId, ticker, amount));
  }
}
