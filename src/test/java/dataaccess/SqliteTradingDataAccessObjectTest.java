package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Account;
import entity.JournalEntry;
import entity.JournalEntryFactory;
import entity.LedgerAccount;
import entity.LedgerBalance;
import entity.Money;
import entity.Order;
import entity.OrderSide;
import entity.Trade;
import entity.User;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import usecase.buy.DuplicateOrderException;
import usecase.tradehistory.TradeHistoryFilter;

/** Tests for {@link SqliteTradingDataAccessObject}, on an in-memory database. */
class SqliteTradingDataAccessObjectTest {

  private static final Instant NOW = Instant.parse("2026-11-29T14:30:00.250Z");

  private final SqliteDatabase database = SqliteDatabase.openInMemory();
  private final SqliteTradingDataAccessObject dataAccess =
      new SqliteTradingDataAccessObject(database);

  @BeforeEach
  void saveAlice() {
    saveAliceIn(database);
  }

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  // Reading

  @Test
  void existsByOrderId_noOrders_returnsFalse() {
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void findAccountByUserId_savedUser_returnsTheirAccount() {
    assertEquals("acc-1", dataAccess.findAccountByUserId("user-1").orElseThrow().getId());
  }

  @Test
  void findAccountByUserId_unknownUser_returnsEmpty() {
    assertEquals(Optional.empty(), dataAccess.findAccountByUserId("user-9"));
  }

  @Test
  void findJournalEntries_newUser_returnsTheDeposit() {
    assertEquals(List.of(deposit()), dataAccess.findJournalEntries("acc-1"));
  }

  // executeTrade

  @Test
  void executeTrade_newOrder_savesOrderTradePositionAndEntry() {
    // Action
    buy("1", "AAPL", 10, "190.00");

    // Assertion
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(1, count("trades WHERE id = 'trade-1' AND order_id = 'order-1'"
        + " AND price_per_share_cents = 19000 AND sold_at_millis = " + NOW.toEpochMilli()));
    assertEquals(1, count("journal_entries WHERE id = 'entry-1' AND trade_id = 'trade-1'"));
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("1900.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(Money.of("98100.00"), cash());
  }

  @Test
  void executeTrade_tickerAlreadyHeld_addsToThePosition() {
    // Action
    buy("1", "AAPL", 10, "100.00");
    buy("2", "AAPL", 10, "120.00");
    buy("3", "MSFT", 1, "400.00");

    // Assertion
    assertEquals(20L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("2200.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(1L, account().getTotalTicketHeld("MSFT"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "BEFORE INSERT ON orders",
      "BEFORE INSERT ON trades",
      "BEFORE INSERT ON positions",
      "BEFORE INSERT ON journal_entries",
      "BEFORE INSERT ON journal_lines",
      "BEFORE INSERT ON journal_lines WHEN NEW.line_number = 2"})
  void executeTrade_failsPartway_leavesNoPartialRows(String failingStep) {
    // Inputs: a trigger makes that one step fail, so every step before it has already run
    String before = everyRowCount();
    makeFail(failingStep);

    // Action
    assertThrows(DatabaseException.class, () -> buy("1", "AAPL", 10, "190.00"));

    // Assertion
    assertEquals(before, everyRowCount());
    assertFalse(dataAccess.existsByOrderId("order-1"));
    assertEquals(Money.of("100000.00"), cash());
  }

  @Test
  void executeTrade_failsAfterGrowingPosition_leavesPositionAsItWas() {
    // Inputs: the second buy changes an existing row instead of adding one
    buy("1", "AAPL", 10, "100.00");
    makeFail("BEFORE INSERT ON journal_entries");

    // Action
    assertThrows(DatabaseException.class, () -> buy("2", "AAPL", 5, "120.00"));

    // Assertion
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("1000.00"), account().getPosition("AAPL").getTotalCost());
  }

  @Test
  void executeTrade_afterFailure_sameOrderCanBeTriedAgain() {
    // Inputs
    makeFail("BEFORE INSERT ON journal_entries");
    assertThrows(DatabaseException.class, () -> buy("1", "AAPL", 10, "190.00"));
    run("DROP TRIGGER forced_failure");

    // Action
    buy("1", "AAPL", 10, "190.00");

    // Assertion
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void executeTrade_sameOrderIdTwice_throwsAndSavesNothingTheSecondTime() {
    // Inputs
    buy("1", "AAPL", 10, "190.00");
    String before = everyRowCount();

    // Action / Assertion
    assertThrows(DuplicateOrderException.class, () -> dataAccess.executeTrade(
        filledOrder("order-1", "AAPL", 10), trade("trade-2", "AAPL", 10, "190.00"),
        entry("entry-2", trade("trade-2", "AAPL", 10, "190.00"))));
    assertEquals(before, everyRowCount());
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void executeTrade_repeatedTradeId_isNotReportedAsDuplicateOrder() {
    // Inputs
    buy("1", "AAPL", 10, "190.00");
    Trade repeated = trade("trade-1", "AAPL", 10, "190.00");

    // Action / Assertion
    assertThrows(DatabaseException.class, () -> dataAccess.executeTrade(
        filledOrder("order-2", "AAPL", 10), repeated, entry("entry-2", repeated)));
    assertFalse(dataAccess.existsByOrderId("order-2"));
  }

  @Test
  void executeTrade_sameOrderIdFromManyThreads_savesExactlyOnce() throws Exception {
    // Inputs
    int threads = 8;
    ExecutorService pool = Executors.newFixedThreadPool(threads);
    CountDownLatch start = new CountDownLatch(1);
    AtomicInteger refused = new AtomicInteger();
    List<Future<?>> results = new ArrayList<>();

    // Action: every thread waits at the latch, then all try the same order id at once
    for (int i = 0; i < threads; i++) {
      Trade trade = trade("trade-" + i, "AAPL", 10, "190.00");
      JournalEntry entry = entry("entry-" + i, trade);
      results.add(pool.submit(() -> {
        start.await();
        try {
          dataAccess.executeTrade(filledOrder("order-1", "AAPL", 10), trade, entry);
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
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(2, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void executeTrade_unknownAccount_throwsAndSavesNothing() {
    // Inputs
    Order order = filledOrder("order-1", "acc-9", "AAPL", 10);
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-9", "trade-1");

    // Action / Assertion
    assertThrows(DatabaseException.class,
        () -> dataAccess.executeTrade(order, trade, entry("entry-1", trade)));
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void executeTrade_tradeOrEntryDoesNotMatchOrder_throwsAndSavesNothing() {
    // Inputs
    String before = everyRowCount();
    Order order = filledOrder("order-1", "AAPL", 10);
    Trade right = trade("trade-1", "AAPL", 10, "190.00");
    Trade otherTicker = trade("trade-1", "MSFT", 10, "190.00");
    Trade otherQuantity = trade("trade-1", "AAPL", 11, "190.00");
    Trade otherAccount = new Trade(
        "AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-2", "trade-1");
    Trade otherSide = new Trade(
        "AAPL", OrderSide.SELL, 10, Money.of("190.00"), NOW, "acc-1", "trade-1");

    // Action / Assertion
    for (Trade wrong : List.of(otherTicker, otherQuantity, otherAccount, otherSide)) {
      assertThrows(IllegalArgumentException.class,
          () -> dataAccess.executeTrade(order, wrong, entry("entry-1", right)));
    }
    assertThrows(IllegalArgumentException.class,
        () -> dataAccess.executeTrade(order, right, entry("entry-1", otherAccount)));
    assertEquals(before, everyRowCount());
  }

  @Test
  void executeTrade_unfilledOrder_throwsAndSavesNothing() {
    // Inputs
    Order unfilled = pendingOrder("order-2", "acc-1", "AAPL", 10);
    Trade trade = trade("trade-1", "AAPL", 10, "190.00");

    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> dataAccess.executeTrade(unfilled, trade, entry("entry-1", trade)));
    assertFalse(dataAccess.existsByOrderId(unfilled.getId()));
  }

  // executeTrade for a sell (SCRUM-34)

  @Test
  void executeTrade_sellPart_lowersThePositionAtAverageCost() {
    // Inputs: 10 at $100 and 10 at $120, so $110 each on average
    buy("1", "AAPL", 10, "100.00");
    buy("2", "AAPL", 10, "120.00");

    // Action
    sell("3", "AAPL", 5, "150.00", Money.of("550.00"));

    // Assertion
    assertEquals(15L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("1650.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(1, count("orders WHERE id = 'order-3' AND side = 'SELL' AND status = 'FILLED'"));
    assertEquals(1, count("trades WHERE id = 'trade-3' AND order_id = 'order-3'"));
    // $100,000 - $1,000 - $1,200 + $750
    assertEquals(Money.of("98550.00"), cash());
  }

  @Test
  void executeTrade_sellWholePosition_deletesItsRow() {
    // Inputs
    buy("1", "AAPL", 10, "100.00");

    // Action
    sell("2", "AAPL", 10, "90.00", Money.of("1000.00"));

    // Assertion
    assertEquals(0, count("positions"));
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("99900.00"), cash());
  }

  @Test
  void executeTrade_sellMoreThanHeld_throwsAndSavesNothing() {
    // Inputs
    buy("1", "AAPL", 5, "100.00");
    String before = everyRowCount();

    // Action / Assertion
    assertThrows(entity.TradeException.class,
        () -> sell("2", "AAPL", 6, "100.00", Money.of("500.00")));
    assertThrows(entity.TradeException.class,
        () -> sell("3", "MSFT", 1, "100.00", Money.of("100.00")));
    assertEquals(before, everyRowCount());
    assertEquals(5L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void executeTrade_sharesBoughtSinceTheCostWasWorkedOut_takesOffTheEntrysCost() {
    // Inputs: the sale's cost ($500 for 5) was worked out from the first 10 shares at $100,
    // then 10 more were bought at $200
    buy("1", "AAPL", 10, "100.00");
    buy("2", "AAPL", 10, "200.00");

    // Action
    sell("3", "AAPL", 5, "150.00", Money.of("500.00"));

    // Assertion: the position and the ledger agree
    assertEquals(15L, account().getTotalTicketHeld("AAPL"));
    assertEquals(Money.of("2500.00"), account().getPosition("AAPL").getTotalCost());
    assertEquals(Money.of("2500.00"), LedgerBalance.balanceOf(
        LedgerAccount.INVESTMENTS_AT_COST, dataAccess.findJournalEntries("acc-1")));
  }

  @Test
  void executeTrade_sellCostDoesNotFitThePosition_throwsAndSavesNothing() {
    // Inputs
    buy("1", "AAPL", 10, "100.00");
    String before = everyRowCount();

    // Action / Assertion: all 10 shares, but only part of their $1,000 cost
    assertThrows(entity.TradeException.class,
        () -> sell("2", "AAPL", 10, "100.00", Money.of("900.00")));
    assertEquals(before, everyRowCount());
    assertEquals(Money.of("1000.00"), account().getPosition("AAPL").getTotalCost());
  }

  @Test
  void executeTrade_sellFailsPartway_leavesThePositionAsItWas() {
    // Inputs
    buy("1", "AAPL", 10, "100.00");
    makeFail("BEFORE INSERT ON journal_entries");

    // Action / Assertion
    assertThrows(DatabaseException.class,
        () -> sell("2", "AAPL", 10, "100.00", Money.of("1000.00")));
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertFalse(dataAccess.existsByOrderId("order-2"));
  }

  @Test
  void executeTrade_tradeWithoutTime_throwsAndSavesNothing() {
    // Inputs
    Trade noTime = new Trade(
        "AAPL", OrderSide.BUY, 10, Money.of("190.00"), null, "acc-1", "trade-1");

    // Action / Assertion
    assertThrows(NullPointerException.class, () -> dataAccess.executeTrade(
        filledOrder("order-1", "AAPL", 10), noTime, entry("entry-1", noTime)));
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void executeTrade_databaseReopened_keepsTheBuy(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("test.db");
    Trade trade = trade("trade-1", "AAPL", 10, "190.00");
    try (SqliteDatabase first = SqliteDatabase.openFile(file)) {
      saveAliceIn(first);
      new SqliteTradingDataAccessObject(first).executeTrade(
          filledOrder("order-1", "AAPL", 10), trade, entry("entry-1", trade));
    }

    // Action / Assertion
    try (SqliteDatabase second = SqliteDatabase.openFile(file)) {
      SqliteTradingDataAccessObject reopened = new SqliteTradingDataAccessObject(second);
      assertTrue(reopened.existsByOrderId("order-1"));
      assertEquals(10L,
          reopened.findAccountByUserId("user-1").orElseThrow().getTotalTicketHeld("AAPL"));
      assertEquals(List.of(deposit(), entry("entry-1", trade)),
          reopened.findJournalEntries("acc-1"));
    }
  }

  // saveRejectedOrder

  @Test
  void saveRejectedOrder_newOrder_savesOnlyTheOrder() {
    // Action
    dataAccess.saveRejectedOrder(rejectedOrder("order-1"));

    // Assertion
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(1, count("orders WHERE status = 'REJECTED'"));
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
    assertEquals(0, count("trades"));
    assertEquals(Money.of("100000.00"), cash());
  }

  @Test
  void saveRejectedOrder_sameOrderIdTwice_throws() {
    // Inputs
    dataAccess.saveRejectedOrder(rejectedOrder("order-1"));

    // Action / Assertion
    assertThrows(DuplicateOrderException.class,
        () -> dataAccess.saveRejectedOrder(rejectedOrder("order-1")));
  }

  @Test
  void executeTrade_idOfRejectedOrder_throws() {
    // Inputs: a rejected order uses up its id
    dataAccess.saveRejectedOrder(rejectedOrder("order-1"));

    // Action / Assertion
    assertThrows(DuplicateOrderException.class, () -> buy("1", "AAPL", 10, "190.00"));
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
  }

  // findTrades

  @Test
  void findTrades_noFilter_returnsTheAccountsTradesOldestFirst() {
    // Inputs: ids out of order, so the order can't come from them
    Trade first = buyAt("z", "AAPL", NOW);
    Trade second = buyAt("a", "MSFT", NOW);

    // Action / Assertion
    assertEquals(List.of(first, second), find(null, null, null));
  }

  @Test
  void findTrades_otherAccount_returnsNothing() {
    // Inputs
    buyAt("1", "AAPL", NOW);

    // Action / Assertion
    assertEquals(List.of(),
        dataAccess.findTrades(new TradeHistoryFilter("acc-2", null, null, null)));
  }

  @Test
  void findTrades_ticker_returnsOnlyThatTicker() {
    // Inputs
    buyAt("1", "AAPL", NOW);
    Trade microsoft = buyAt("2", "MSFT", NOW);

    // Action / Assertion
    assertEquals(List.of(microsoft), find("MSFT", null, null));
  }

  @Test
  void findTrades_dates_includesStartAndExcludesEnd() {
    // Inputs
    Trade early = buyAt("1", "AAPL", NOW.minusMillis(1));
    Trade atStart = buyAt("2", "AAPL", NOW);
    Trade atEnd = buyAt("3", "AAPL", NOW.plusSeconds(60));

    // Action / Assertion
    assertEquals(List.of(atStart), find(null, NOW, NOW.plusSeconds(60)));
    assertEquals(List.of(atStart, atEnd), find(null, NOW, null));
    assertEquals(List.of(early), find(null, null, NOW));
  }

  @Test
  void findTrades_rejectedOrder_isNotTrade() {
    // Inputs
    dataAccess.saveRejectedOrder(rejectedOrder("order-1"));

    // Action / Assertion
    assertEquals(List.of(), find(null, null, null));
  }

  // Helpers

  private Trade buyAt(String number, String ticker, Instant when) {
    Trade trade = new Trade(
        ticker, OrderSide.BUY, 1, Money.of("190.00"), when, "acc-1", "trade-" + number);
    dataAccess.executeTrade(
        filledOrder("order-" + number, ticker, 1), trade, entry("entry-" + number, trade));
    return trade;
  }

  private List<Trade> find(String ticker, Instant from, Instant toExclusive) {
    return dataAccess.findTrades(new TradeHistoryFilter("acc-1", ticker, from, toExclusive));
  }

  /** Saves user-1 with account acc-1 and a $100,000 opening deposit. */
  private static void saveAliceIn(SqliteDatabase database) {
    new SqliteUserDataAccessObject(database).saveNewUser(
        new User("user-1", "alice", "hash"), new Account("acc-1", "user-1"), deposit());
  }

  /** Saves a filled buy for acc-1, with ids that end in {@code number}. */
  private void buy(String number, String ticker, long quantity, String price) {
    Trade trade = trade("trade-" + number, ticker, quantity, price);
    dataAccess.executeTrade(filledOrder("order-" + number, ticker, quantity), trade,
        entry("entry-" + number, trade));
  }

  /** Saves a filled sell for acc-1, with ids that end in {@code number}. */
  private void sell(String number, String ticker, long quantity, String price,
      Money costRemoved) {
    Order order = pendingOrder("order-" + number, "acc-1", ticker, quantity);
    order.setSide(OrderSide.SELL);
    order.fillOrder();
    Trade trade = new Trade(
        ticker, OrderSide.SELL, quantity, Money.of(price), NOW, "acc-1", "trade-" + number);
    dataAccess.executeTrade(order, trade,
        JournalEntryFactory.forSell("entry-" + number, NOW, trade, costRemoved, Money.ZERO));
  }

  private static JournalEntry deposit() {
    return JournalEntryFactory.forOpeningDeposit(
        "entry-deposit", "acc-1", NOW, Money.of("100000.00"));
  }

  private static Trade trade(String id, String ticker, long quantity, String price) {
    return new Trade(ticker, OrderSide.BUY, quantity, Money.of(price), NOW, "acc-1", id);
  }

  private static JournalEntry entry(String id, Trade trade) {
    return JournalEntryFactory.forBuy(id, NOW, trade, Money.ZERO);
  }

  private static Order filledOrder(String id, String ticker, long quantity) {
    return filledOrder(id, "acc-1", ticker, quantity);
  }

  private static Order filledOrder(String id, String accountId, String ticker, long quantity) {
    Order order = pendingOrder(id, accountId, ticker, quantity);
    order.fillOrder();
    return order;
  }

  private static Order rejectedOrder(String id) {
    Order order = pendingOrder(id, "acc-1", "AAPL", 10);
    order.rejectOrder();
    return order;
  }

  private static Order pendingOrder(String id, String accountId, String ticker, long quantity) {
    Order order = new Order(id, accountId, ticker);
    order.setSide(OrderSide.BUY);
    order.setAmount(quantity);
    return order;
  }

  private Account account() {
    return dataAccess.findAccountByUserId("user-1").orElseThrow();
  }

  private Money cash() {
    return LedgerBalance.balanceOf(LedgerAccount.CASH, dataAccess.findJournalEntries("acc-1"));
  }

  /** Makes one kind of write fail, for example {@code BEFORE INSERT ON trades}. */
  private void makeFail(String when) {
    run("CREATE TRIGGER forced_failure " + when
        + " BEGIN SELECT RAISE(ABORT, 'forced failure'); END");
  }

  private void run(String sql) {
    database.inTransaction(connection -> {
      try (Statement statement = connection.createStatement()) {
        statement.executeUpdate(sql);
      }
    });
  }

  private String everyRowCount() {
    List<String> counts = new ArrayList<>();
    for (String table : List.of("users", "accounts", "positions", "orders", "trades",
        "journal_entries", "journal_lines")) {
      counts.add(table + "=" + count(table));
    }
    return String.join(", ", counts);
  }

  /** Counts rows; {@code tableAndCondition} may include a {@code WHERE}. */
  private long count(String tableAndCondition) {
    return database.read(connection -> {
      try (Statement statement = connection.createStatement();
          ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM " + tableAndCondition)) {
        rows.next();
        return rows.getLong(1);
      }
    });
  }
}
