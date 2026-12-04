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
    Trade trade = trade("buy-trade", OrderSide.BUY, 10, "150.00");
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

  @Test
  void executeTrade_sharesBoughtSinceTheCostWasWorkedOut_takesOffTheEntrysCost() {
    // Inputs: the sale's cost ($750 for 5) was worked out from the first 10 shares, then 10
    // more were bought at $200
    Trade more = trade("buy-trade-2", OrderSide.BUY, 10, "200.00");
    dataAccess.executeTrade(order("buy-order-2", OrderSide.BUY, 10), more,
        JournalEntryFactory.forBuy("buy-entry-2", NOW, more, Money.ZERO));

    // Action
    sell("1", 5, "170.00", "750.00");

    // Assertion: the position and the ledger agree
    assertEquals(15L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("2750.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(Money.of("2750.00"), LedgerBalance.balanceOf(
        LedgerAccount.INVESTMENTS_AT_COST, dataAccess.findJournalEntries("acc-1")));
  }

  @Test
  void executeTrade_costDoesNotFitThePosition_throwsAndSavesNothing() {
    // Action / Assertion: all 10 shares, but only part of their $1,500 cost
    assertThrows(TradeException.class, () -> sell("1", 10, "150.00", "1000.00"));
    assertFalse(dataAccess.existsByOrderId("order-1"));
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("1500.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(Money.of("8500.00"), cash());
  }

  // ---- Helpers ----

  private void sell(String number, long quantity, String price, String costRemoved) {
    Trade trade = trade("trade-" + number, OrderSide.SELL, quantity, price);
    dataAccess.executeTrade(order("order-" + number, OrderSide.SELL, quantity), trade,
        JournalEntryFactory.forSell(
            "entry-" + number, NOW, trade, Money.of(costRemoved), Money.ZERO));
  }

  private static Trade trade(String id, OrderSide side, long quantity, String price) {
    return new Trade("AAPL", side, quantity, Money.of(price), NOW, "acc-1", id);
  }

  private static Order order(String id, OrderSide side, long quantity) {
    Order order = new Order(id, "acc-1", "AAPL");
    order.setSide(side);
    order.setAmount(quantity);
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
