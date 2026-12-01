package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class OrderTest {

  // fillOrder

  @Test
  void fillOrder_completePendingOrder_isFilled() {
    // Inputs
    Order order = pendingOrder();

    // Action
    order.fillOrder();

    // Assertion
    assertEquals(OrderStatus.FILLED, order.getStatus());
  }

  @Test
  void fillOrder_missingSide_throws() {
    // Inputs
    Order order = new Order("order-1", "account-1", "AAPL");
    order.setAmount(10);

    // Action and assertion
    assertReason(OrderException.Reason.MISSING_SIDE, order::fillOrder);
    assertEquals(OrderStatus.PENDING, order.getStatus());
  }

  @Test
  void fillOrder_missingAmount_throws() {
    // Inputs
    Order order = new Order("order-1", "account-1", "AAPL");
    order.setSide(OrderSide.BUY);

    // Action and assertion
    assertReason(OrderException.Reason.INVALID_QUANTITY, order::fillOrder);
    assertEquals(OrderStatus.PENDING, order.getStatus());
  }

  @Test
  void fillOrder_alreadyFilled_throws() {
    // Inputs
    Order order = filledOrder();

    // Action and assertion
    assertReason(OrderException.Reason.ALREADY_FILLED, order::fillOrder);
  }

  @Test
  void fillOrder_rejected_throws() {
    // Inputs
    Order order = pendingOrder();
    order.rejectOrder();

    // Action and assertion
    assertReason(OrderException.Reason.ALREADY_REJECTED, order::fillOrder);
    assertEquals(OrderStatus.REJECTED, order.getStatus());
  }

  // rejectOrder

  @Test
  void rejectOrder_pending_isRejected() {
    // Inputs
    Order order = pendingOrder();

    // Action
    order.rejectOrder();

    // Assertion
    assertEquals(OrderStatus.REJECTED, order.getStatus());
  }

  @Test
  void rejectOrder_filled_throws() {
    // Inputs
    Order order = filledOrder();

    // Action and assertion
    assertReason(OrderException.Reason.ALREADY_FILLED, order::rejectOrder);
    assertEquals(OrderStatus.FILLED, order.getStatus());
  }

  @Test
  void rejectOrder_alreadyRejected_throws() {
    // Inputs
    Order order = pendingOrder();
    order.rejectOrder();

    // Action and assertion
    assertReason(OrderException.Reason.ALREADY_REJECTED, order::rejectOrder);
  }

  // setSide

  @Test
  void setSide_pending_setsSide() {
    // Inputs
    Order order = pendingOrder();

    // Action
    boolean result = order.setSide(OrderSide.SELL);

    // Assertion
    assertTrue(result);
    assertEquals(OrderSide.SELL, order.getSide());
  }

  @Test
  void setSide_filled_leavesSideUnchanged() {
    // Inputs
    Order order = filledOrder();

    // Action
    boolean result = order.setSide(OrderSide.SELL);

    // Assertion
    assertFalse(result);
    assertEquals(OrderSide.BUY, order.getSide());
  }

  // setAmount

  @Test
  void setAmount_pending_setsAmount() {
    // Inputs
    Order order = pendingOrder();

    // Action
    boolean result = order.setAmount(25);

    // Assertion
    assertTrue(result);
    assertEquals(25, order.getAmount());
  }

  @Test
  void setAmount_zero_throws() {
    // Inputs
    Order order = pendingOrder();

    // Action and assertion
    assertReason(OrderException.Reason.INVALID_QUANTITY, () -> order.setAmount(0));
    assertEquals(10, order.getAmount());
  }

  @Test
  void setAmount_negative_throws() {
    // Inputs
    Order order = pendingOrder();

    // Action and assertion
    assertReason(OrderException.Reason.INVALID_QUANTITY, () -> order.setAmount(-5));
    assertEquals(10, order.getAmount());
  }

  @Test
  void setAmount_filled_leavesAmountUnchanged() {
    // Inputs
    Order order = filledOrder();

    // Action
    boolean result = order.setAmount(25);

    // Assertion
    assertFalse(result);
    assertEquals(10, order.getAmount());
  }

  @Test
  void setAmount_filledWithInvalidAmount_returnsFalse() {
    // Inputs
    Order order = filledOrder();

    // Action
    boolean result = order.setAmount(0);

    // Assertion
    assertFalse(result);
    assertEquals(10, order.getAmount());
  }

  // Helpers

  /** A complete pending order that is ready to be filled. */
  private static Order pendingOrder() {
    Order order = new Order("order-1", "account-1", "AAPL");
    order.setSide(OrderSide.BUY);
    order.setAmount(10);
    return order;
  }

  /** A complete order that has already been filled. */
  private static Order filledOrder() {
    Order order = pendingOrder();
    order.fillOrder();
    return order;
  }

  private static void assertReason(OrderException.Reason expected, Executable action) {
    OrderException e = assertThrows(OrderException.class, action);
    assertEquals(expected, e.getReason());
  }
}
