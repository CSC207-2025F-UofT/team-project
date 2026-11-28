package usecase.buy;

/**
 * Receives the outcome of the buy use case. The presenter implements it to update the
 * screen; tests implement it to record what happened. Exactly one method is called for each
 * {@link BuyInputBoundary#execute} call.
 */
public interface BuyOutputBoundary {

  /**
   * Called when the order was filled: the shares were bought and the cash was taken.
   *
   * @param outputData what was bought, what it cost, and the cash left afterwards
   */
  void prepareSuccessView(BuyOutputData outputData);

  /**
   * Called when the order was not filled, either because it was rejected (not enough cash)
   * or because something failed (for example, no price was available). No shares were bought
   * and no cash was taken.
   *
   * @param error a message explaining what went wrong, ready to show to the user
   */
  void prepareFailView(String error);

  /**
   * Called when an order with the same id was already handled, for example after a double
   * click. Nothing was bought this time; the first request reports the real result.
   */
  void prepareAlreadyProcessedView();
}
