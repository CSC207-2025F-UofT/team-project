package usecase.buy;

/**
 * Works out what a buy would cost before the user confirms it: the current price, the fee and
 * the estimated total. It buys nothing and saves nothing.
 */
public interface PreviewBuyInputBoundary {

  /**
   * Prices the order on the ticket. The result goes to the {@link PreviewBuyOutputBoundary}.
   *
   * @param inputData the ticker and number of shares on the ticket
   */
  void execute(PreviewBuyInputData inputData);
}
