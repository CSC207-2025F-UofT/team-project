package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Account;
import entity.EntrySide;
import entity.JournalEntry;
import entity.JournalEntryFactory;
import entity.LedgerAccount;
import entity.LedgerLine;
import entity.Money;
import entity.Order;
import entity.OrderSide;
import entity.Trade;
import entity.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import usecase.buy.DuplicateOrderException;

/** Tests for the buy use case's methods on {@link InMemoryUserDataAccessObject}. */
class InMemoryUserDataAccessObjectBuyTest {

  private static final Instant NOW = Instant.parse("2026-11-28T14:30:00Z");

  private final InMemoryUserDataAccessObject dataAccess = new InMemoryUserDataAccessObject();

  private final Account account = new Account("acc-1", "user-1");

  @Test
  void existsByOrderId_noOrders_returnsFalse() {
    // Action / Assertion
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void findAccountByUserId_savedUser_returnsTheirAccount() {
    // Inputs
    saveUser();

    // Action
    Optional<Account> found = dataAccess.findAccountByUserId("user-1");

    // Assertion
    assertEquals(Optional.of(account), found);
  }

  @Test
  void findAccountByUserId_unknownUser_returnsEmpty() {
    // Inputs
    saveUser();

    // Action / Assertion
    assertEquals(Optional.empty(), dataAccess.findAccountByUserId("user-2"));
  }

  @Test
  void findJournalEntries_twoAccounts_returnsOnlyThatAccountsEntries() {
    // Inputs
    saveUser();
    User bob = new User("user-2", "bob", "hash");
    dataAccess.saveNewUser(bob, new Account("acc-2", "user-2"), depositFor("acc-2"));

    // Action
    List<JournalEntry> found = dataAccess.findJournalEntries("acc-1");

    // Assertion
    assertEquals(List.of(depositFor("acc-1")), found);
  }

  @Test
  void executeTrade_newOrder_savesOrderPositionAndEntry() {
    // Inputs
    saveUser();

    // Action
    dataAccess.executeTrade(order("order-1"), trade("trade-1"), buyEntry("entry-buy-1"));

    // Assertion
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(10L, account.getTotalTicketHeld("AAPL"));
    assertEquals(2, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void executeTrade_sameOrderIdTwice_throwsAndSavesNothingTheSecondTime() {
    // Inputs
    saveUser();
    dataAccess.executeTrade(order("order-1"), trade("trade-1"), buyEntry("entry-buy-1"));

    // Action / Assertion
    assertThrows(DuplicateOrderException.class,
        () -> dataAccess.executeTrade(order("order-1"), trade("trade-2"), buyEntry("entry-2")));
    assertEquals(10L, account.getTotalTicketHeld("AAPL"));
    assertEquals(2, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void executeTrade_unknownAccount_throwsAndSavesNothing() {
    // Action / Assertion: no user was saved, so account acc-1 doesn't exist
    assertThrows(IllegalStateException.class,
        () -> dataAccess.executeTrade(order("order-1"), trade("trade-1"), buyEntry("entry-1")));
    assertFalse(dataAccess.existsByOrderId("order-1"));
    assertEquals(List.of(), dataAccess.findJournalEntries("acc-1"));
  }

  @Test
  void executeTrade_sameOrderIdFromManyThreads_savesExactlyOnce() throws Exception {
    // Inputs
    saveUser();
    int threads = 8;
    ExecutorService pool = Executors.newFixedThreadPool(threads);
    CountDownLatch start = new CountDownLatch(1);
    AtomicInteger refused = new AtomicInteger();
    List<Future<?>> results = new ArrayList<>();

    // Action: every thread waits at the latch, then all try the same order id at once
    for (int i = 0; i < threads; i++) {
      String suffix = String.valueOf(i);
      results.add(pool.submit(() -> {
        start.await();
        try {
          dataAccess.executeTrade(
              order("order-1"), trade("trade-" + suffix), buyEntry("entry-" + suffix));
        } catch (DuplicateOrderException e) {
          refused.incrementAndGet();
        }
        return null;
      }));
    }
    start.countDown();
    for (Future<?> result : results) {
      result.get(5, TimeUnit.SECONDS);
    }
    pool.shutdown();

    // Assertion
    assertEquals(threads - 1, refused.get());
    assertEquals(10L, account.getTotalTicketHeld("AAPL"));
    assertEquals(2, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void saveRejectedOrder_newOrder_savesOnlyTheOrder() {
    // Inputs
    saveUser();

    // Action
    dataAccess.saveRejectedOrder(order("order-1"));

    // Assertion
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(0L, account.getTotalTicketHeld("AAPL"));
    assertEquals(1, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void saveRejectedOrder_sameOrderIdTwice_throws() {
    // Inputs
    saveUser();
    dataAccess.saveRejectedOrder(order("order-1"));

    // Action / Assertion
    assertThrows(DuplicateOrderException.class,
        () -> dataAccess.saveRejectedOrder(order("order-1")));
  }

  @Test
  void executeTrade_idOfRejectedOrder_throws() {
    // Inputs: a rejected order uses up its id
    saveUser();
    dataAccess.saveRejectedOrder(order("order-1"));

    // Action / Assertion
    assertThrows(DuplicateOrderException.class,
        () -> dataAccess.executeTrade(order("order-1"), trade("trade-1"), buyEntry("entry-1")));
    assertEquals(0L, account.getTotalTicketHeld("AAPL"));
  }

  /** Saves user-1 with account acc-1 and a $100,000 opening deposit. */
  private void saveUser() {
    dataAccess.saveNewUser(new User("user-1", "alice", "hash"), account, depositFor("acc-1"));
  }

  private static JournalEntry depositFor(String accountId) {
    return JournalEntryFactory.forOpeningDeposit(
        "entry-" + accountId, accountId, NOW, Money.of("100000.00"));
  }

  private static Order order(String orderId) {
    return new Order(orderId, "acc-1", "AAPL");
  }

  /** A trade of 10 AAPL at $190.00 for account acc-1. */
  private static Trade trade(String tradeId) {
    return new Trade("AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-1", tradeId);
  }

  /** The ledger entry for a $1,900.00 buy with no commission. */
  private static JournalEntry buyEntry(String entryId) {
    Money cost = Money.of("1900.00");
    return new JournalEntry(entryId, "acc-1", "Buy 10 AAPL", NOW, List.of(
        new LedgerLine(LedgerAccount.INVESTMENTS_AT_COST, EntrySide.DEBIT, cost),
        new LedgerLine(LedgerAccount.CASH, EntrySide.CREDIT, cost)));
  }
}
