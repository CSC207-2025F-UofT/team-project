package usecase.buy;

/**
 * Thrown by the data store when an order is saved with an id that is already taken. It is
 * the store's backstop for two requests with the same order id arriving at the same time:
 * the first one is saved, and the second one gets this exception instead.
 */
public class DuplicateOrderException extends RuntimeException {

  /**
   * Creates the exception for an order id that is already taken.
   *
   * @param orderId the id that was already saved
   */
  public DuplicateOrderException(String orderId) {
    super("An order with id " + orderId + " was already saved.");
  }
}
