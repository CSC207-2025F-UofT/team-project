package usecase.sell;

/**
 * The sell use case, as seen by the controller. The controller calls {@link #execute}
 * without knowing which class does the work.
 */
public interface SellInputBoundary {

  /**
   * Tries to sell shares at the current market price. An order id that was already used is
   * never sold again. The outcome is reported to the {@link SellOutputBoundary}, not returned.
   *
   * @param inputData what the user entered on the trade ticket
   */
  void execute(SellInputData inputData);
}
