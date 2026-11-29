package usecase.buy;

/**
 * The buy use case, as seen by the controller. The controller calls {@link #execute}
 * without knowing which class does the work.
 */
public interface BuyInputBoundary {

  /**
   * Tries to buy shares at the current market price. An order id that was already used is
   * never bought again. The outcome is reported to the {@link BuyOutputBoundary}, not
   * returned.
   *
   * @param inputData what the user entered on the trade ticket
   */
  void execute(BuyInputData inputData);
}
