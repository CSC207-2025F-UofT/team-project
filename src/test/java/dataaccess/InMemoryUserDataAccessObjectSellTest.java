package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Account;
import entity.JournalEntryFactory;
import entity.LedgerAccount;
import entity.LedgerBalance;
import entity.Money;
import entity.Order;
import entity.OrderSide;
import entity.OrderType;
import entity.Trade;
import entity.TradeException;
import entity.User;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.buy.DuplicateOrderException;
import usecase.tradehistory.TradeHistoryFilter;

/** Tests for saving a sell through {@code executeTrade} on {@link InMemoryUserDataAccessObject}. */
class InMemoryUserDataAccessObjectSellTest {

  private static final Instant NOW = Instant.parse("2026-12-01T14:30:00Z");

  private final InMemoryUserDataAccessObject dataAccess = new InMemoryUserDataAccessObject();

  @BeforeEach
  void saveAliceWithTenShares() {
    dataAccess.saveNewUser(new User("user-1", "alice", "hash"), new Account("acc-1", "user-1"),
        JournalEntryFactory.forOpeningDeposit("entry-0", "acc-1", NOW, Money.of("10000.00")));
    Trade trade = trade("buy-trade", 10, "150.00");
    dataAccess.executeTrade(order("buy-order", OrderSide.BUY, 10), trade,
        JournalEntryFactory.forBuy("buy-entry", NOW, trade, Money.ZERO));
  }

  @Test
  void executeTrade_sellPart_lowersThePositionAndSavesEverything() {
    // Action
    sell("1", 4, "170.00", "600.00");

    // Assertion
    assertEquals(6L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("900.00"), account().getPosition("AAPL").getTotalCost());
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(2, dataAccess.findTrades(new TradeHistoryFilter("acc-1", null, null, null))
        .size());
    // $10,000 - $1,500 + $680
    assertEquals(Money.of("9180.00"), cash());
  }

  @Test
  void executeTrade_sellWholePosition_closesIt() {
    // Action
    sell("1", 10, "150.00", "1500.00");

    // Assertion
    assertNull(account().getPosition("AAPL"));
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void executeTrade_sellMoreThanHeld_throwsAndSavesNothing() {
    // Action / Assertion
    assertThrows(TradeException.class, () -> sell("1", 11, "150.00", "1500.00"));
    assertFalse(dataAccess.existsByOrderId("order-1"));
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(1, dataAccess.findTrades(new TradeHistoryFilter("acc-1", null, null, null))
        .size());
    assertEquals(Money.of("8500.00"), cash());
  }

  @Test
  void executeTrade_sellSameOrderIdTwice_throwsAndSellsOnce() {
    // Inputs
    sell("1", 2, "150.00", "300.00");

    // Action / Assertion
    assertThrows(DuplicateOrderException.class, () -> sell("1", 2, "150.00", "300.00"));
    assertEquals(8L, account().getTotalTicketHeld("AAPL"));
  }

  // ---- Helpers ----

  private void sell(String number, long quantity, String price, String costRemoved) {
    Trade trade = trade("trade-" + number, quantity, price);
    dataAccess.executeTrade(order("order-" + number, OrderSide.SELL, quantity), trade,
        JournalEntryFactory.forSell(
            "entry-" + number, NOW, trade, Money.of(costRemoved), Money.ZERO));
  }

  private static Trade trade(String id, long quantity, String price) {
    return new Trade("AAPL", quantity, Money.of(price), NOW, "acc-1", id);
  }

  private static Order order(String id, OrderSide side, long quantity) {
    Order order = new Order(id, "acc-1", "AAPL");
    order.setSide(side);
    order.setOrderType(OrderType.MARKET);
    order.setAmount(quantity);
    order.acceptOrder();
    order.fillOrder();
    return order;
  }

  private Account account() {
    return dataAccess.findAccountByUserId("user-1").orElseThrow();
  }

  private Money cash() {
    return LedgerBalance.balanceOf(LedgerAccount.CASH, dataAccess.findJournalEntries("acc-1"));
  }
}
