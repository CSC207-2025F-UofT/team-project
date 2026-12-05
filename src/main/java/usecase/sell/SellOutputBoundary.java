package usecase.sell;

/**
 * Receives the outcome of the sell use case. The presenter implements it to update the
 * screen; tests implement it to record what happened. Exactly one method is called for each
 * {@link SellInputBoundary#execute} call.
 */
public interface SellOutputBoundary {

  /**
   * Called when the order was filled: the shares were sold and the cash was received.
   *
   * @param outputData what was sold, what it brought in, the gain or loss, and the cash after
   */
  void prepareSuccessView(SellOutputData outputData);

  /**
   * Called when the order was not filled, either because it was rejected (not enough shares)
   * or because something failed (for example, no price was available). No shares were sold.
   *
   * @param error a message explaining what went wrong, ready to show to the user
   */
  void prepareFailView(String error);

  /**
   * Called when an order with the same id was already handled, for example after a double
   * click. Nothing was sold this time; the first request reports the real result.
   */
  void prepareAlreadyProcessedView();
}
