package usecase.buy;

/** Receives the buy preview. Exactly one method is called for each preview. */
public interface PreviewBuyOutputBoundary {

  /**
   * Called when the order could be priced.
   *
   * @param outputData the price, the fee and the estimated total
   */
  void preparePreviewView(PreviewBuyOutputData outputData);

  /**
   * Called when the order can't be priced yet: no stock, no shares, or no price available.
   * The ticket shows no estimate.
   */
  void prepareNoPreviewView();
}
