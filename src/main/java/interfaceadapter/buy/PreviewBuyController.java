package interfaceadapter.buy;

import java.util.Objects;
import usecase.buy.PreviewBuyInputBoundary;
import usecase.buy.PreviewBuyInputData;

/** Asks the preview use case to price the order on the trade ticket. */
public class PreviewBuyController {

  private final PreviewBuyInputBoundary previewInteractor;

  /**
   * Creates the controller.
   *
   * @param previewInteractor the preview use case to call
   * @throws NullPointerException if {@code previewInteractor} is null
   */
  public PreviewBuyController(PreviewBuyInputBoundary previewInteractor) {
    this.previewInteractor = Objects.requireNonNull(previewInteractor, "previewInteractor");
  }

  /**
   * Prices the order on the ticket.
   *
   * @param ticker the stock symbol on the ticket
   * @param amount the number of whole shares on the ticket
   */
  public void execute(String ticker, long amount) {
    previewInteractor.execute(new PreviewBuyInputData(ticker, amount));
  }
}
