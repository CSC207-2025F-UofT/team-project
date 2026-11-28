package interfaceadapter.buy;

/**
 * What the trade ticket shows. At most one of the two is set: an error keeps the ticket open
 * with the message under the form, and a confirmation replaces the form with the success
 * screen.
 *
 * @param error the message from the last failed buy, or {@code null} if there is none
 * @param confirmation what was bought, or {@code null} while the ticket shows the form
 */
public record BuyState(String error, BuyConfirmation confirmation) {

  /** A fresh ticket: the form, with no error and no confirmation. */
  public static final BuyState EMPTY = new BuyState(null, null);
}
