package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Account;
import entity.Money;
import entity.User;
import java.sql.Statement;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for {@link AccountsTable}, on an in-memory database. */
class AccountsTableTest {

  private final SqliteDatabase database = SqliteDatabase.openInMemory();
  private final AccountsTable table = new AccountsTable();

  @BeforeEach
  void saveAccounts() {
    database.inTransaction(connection -> {
      new UsersTable().insert(connection, new User("user-1", "alice", "hash"));
      new UsersTable().insert(connection, new User("user-2", "bob", "hash"));
      table.insert(connection, new Account("acc-1", "user-1"));
      table.insert(connection, new Account("acc-2", "user-2"));
    });
  }

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  @Test
  void findByUserId_unknownUser_returnsEmpty() {
    assertEquals(Optional.empty(), find("user-9"));
  }

  @Test
  void findByUserId_noPositions_returnsAccountHoldingNothing() {
    // Action
    Account account = find("user-1").orElseThrow();

    // Assertion
    assertEquals("acc-1", account.getId());
    assertEquals("user-1", account.getUserId());
    assertEquals(Map.of(), account.getAllPositions());
  }

  @Test
  void findByUserId_severalPositions_returnsOnlyThatAccountsPositions() {
    // Inputs
    insertPosition("acc-1", "AAPL", 10, 190_000);
    insertPosition("acc-1", "MSFT", 5, 210_000);
    insertPosition("acc-2", "TSLA", 3, 75_000);

    // Action
    Account account = find("user-1").orElseThrow();

    // Assertion
    assertEquals(Map.of("AAPL", 10L, "MSFT", 5L), account.getAllPositions());
    assertEquals(Money.of("2100.00"), account.getPosition("MSFT").getTotalCost());
  }

  private Optional<Account> find(String userId) {
    return database.read(connection -> table.findByUserId(connection, userId));
  }

  private void insertPosition(String accountId, String ticker, long quantity, long costCents) {
    database.inTransaction(connection -> {
      try (Statement statement = connection.createStatement()) {
        statement.executeUpdate("INSERT INTO positions VALUES ('" + accountId + "', '" + ticker
            + "', " + quantity + ", " + costCents + ")");
      }
    });
  }
}
