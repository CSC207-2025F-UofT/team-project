package interfaceadapter.sell;

/**
 * What the trade ticket shows for a sell. At most one of the two is set: an error keeps the
 * ticket open with the message under the form, and a confirmation replaces the form with the
 * success screen.
 *
 * @param error the message from the last failed sell, or {@code null} if there is none
 * @param confirmation what was sold, or {@code null} while the ticket shows the form
 */
public record SellState(String error, SellConfirmation confirmation) {

  /** A fresh ticket: the form, with no error and no confirmation. */
  public static final SellState EMPTY = new SellState(null, null);
}
