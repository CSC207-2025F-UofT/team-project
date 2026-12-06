package interfaceadapter.buy;

/**
 * What the trade ticket shows. At most one of {@code error} and {@code confirmation} is set:
 * an error keeps the ticket open with the message under the form, and a confirmation replaces
 * the form with the success screen.
 *
 * @param error the message from the last failed buy, or {@code null} if there is none
 * @param confirmation what was bought, or {@code null} while the ticket shows the form
 * @param preview the price, fee and estimated total of the order on the form, or {@code null}
 *     if it can't be priced yet
 */
public record BuyState(String error, BuyConfirmation confirmation, BuyPreview preview) {

  /** A fresh ticket: the form, with no error, no confirmation and no preview. */
  public static final BuyState EMPTY = new BuyState(null, null, null);

  /**
   * Creates a state with no preview.
   *
   * @param error the message from the last failed buy, or {@code null}
   * @param confirmation what was bought, or {@code null}
   */
  public BuyState(String error, BuyConfirmation confirmation) {
    this(error, confirmation, null);
  }
}
