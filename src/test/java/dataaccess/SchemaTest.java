package dataaccess;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.EntrySide;
import entity.LedgerAccount;
import entity.OrderSide;
import entity.OrderStatus;
import entity.OrderType;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests for the rules in {@code schema.sql}: what the tables accept and what they refuse. */
class SchemaTest {

  private final SqliteDatabase database = SqliteDatabase.openInMemory();

  @BeforeEach
  void saveOneBuy() {
    run("INSERT INTO users VALUES ('user-1', 'alice', 'hash')");
    run("INSERT INTO accounts VALUES ('acc-1', 'user-1')");
    insertOrder("order-1", "BUY", "MARKET", "FILLED");
    run("INSERT INTO trades VALUES ('trade-1', 'order-1', 19000, 1)");
    run("INSERT INTO positions VALUES ('acc-1', 'AAPL', 10, 190000)");
    run("INSERT INTO journal_entries VALUES ('entry-1', 'acc-1', 'trade-1', 'Buy 10 AAPL', 1)");
    insertLine(1, "INVESTMENTS_AT_COST", "DEBIT");
  }

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  @ParameterizedTest
  @EnumSource(OrderSide.class)
  void orders_everyOrderSide_accepted(OrderSide side) {
    assertDoesNotThrow(() -> insertOrder("order-2", side.name(), "MARKET", "FILLED"));
  }

  @ParameterizedTest
  @EnumSource(OrderType.class)
  void orders_everyOrderType_accepted(OrderType type) {
    assertDoesNotThrow(() -> insertOrder("order-2", "BUY", type.name(), "FILLED"));
  }

  @ParameterizedTest
  @EnumSource(OrderStatus.class)
  void orders_everyOrderStatus_accepted(OrderStatus status) {
    assertDoesNotThrow(() -> insertOrder("order-2", "BUY", "MARKET", status.name()));
  }

  @ParameterizedTest
  @EnumSource(LedgerAccount.class)
  void journalLines_everyLedgerAccount_accepted(LedgerAccount account) {
    assertDoesNotThrow(() -> insertLine(2, account.name(), "CREDIT"));
  }

  @ParameterizedTest
  @EnumSource(EntrySide.class)
  void journalLines_everyEntrySide_accepted(EntrySide side) {
    assertDoesNotThrow(() -> insertLine(2, "CASH", side.name()));
  }

  @Test
  void journalEntries_manyWithoutTrade_accepted() {
    assertDoesNotThrow(() -> {
      run("INSERT INTO journal_entries VALUES ('entry-2', 'acc-1', NULL, 'Deposit', 1)");
      run("INSERT INTO journal_entries VALUES ('entry-3', 'acc-1', NULL, 'Deposit', 1)");
    });
  }

  @ParameterizedTest
  @ValueSource(strings = {
      // The same username in another case
      "INSERT INTO users VALUES ('user-2', 'ALICE', 'hash')",
      // A second account for a user, and an account for nobody
      "INSERT INTO accounts VALUES ('acc-2', 'user-1')",
      "INSERT INTO accounts VALUES ('acc-2', 'user-9')",
      // A repeated order id, a status that doesn't exist, and no shares
      "INSERT INTO orders VALUES"
          + " ('order-1', 'acc-1', 'AAPL', 'BUY', 'MARKET', 10, NULL, 'FILLED')",
      "INSERT INTO orders VALUES"
          + " ('order-2', 'acc-1', 'AAPL', 'BUY', 'MARKET', 10, NULL, 'FILED')",
      "INSERT INTO orders VALUES"
          + " ('order-2', 'acc-1', 'AAPL', 'BUY', 'MARKET', 0, NULL, 'FILLED')",
      // A second trade for an order, and a trade for no order
      "INSERT INTO trades VALUES ('trade-2', 'order-1', 19000, 1)",
      "INSERT INTO trades VALUES ('trade-2', 'order-9', 19000, 1)",
      // Half a cent, and a position with no shares
      "INSERT INTO positions VALUES ('acc-1', 'MSFT', 1, 2.5)",
      "INSERT INTO positions VALUES ('acc-1', 'MSFT', 0, 100)",
      // A second entry for a trade, and a repeated line number
      "INSERT INTO journal_entries VALUES ('entry-2', 'acc-1', 'trade-1', 'Buy 10 AAPL', 1)",
      "INSERT INTO journal_lines VALUES ('entry-1', 1, 'CASH', 'CREDIT', 100)"})
  void everyTable_rowThatBreaksRule_refused(String insert) {
    assertThrows(DatabaseException.class, () -> run(insert));
  }

  private void insertOrder(String id, String side, String type, String status) {
    run("INSERT INTO orders VALUES ('" + id + "', 'acc-1', 'AAPL', '" + side + "', '" + type
        + "', 10, NULL, '" + status + "')");
  }

  private void insertLine(int number, String ledgerAccount, String side) {
    run("INSERT INTO journal_lines VALUES ('entry-1', " + number + ", '" + ledgerAccount
        + "', '" + side + "', 190000)");
  }

  private void run(String sql) {
    database.inTransaction(connection -> {
      try (Statement statement = connection.createStatement()) {
        statement.executeUpdate(sql);
      }
    });
  }
}
