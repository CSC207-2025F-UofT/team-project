package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Account;
import entity.JournalEntry;
import entity.JournalEntryFactory;
import entity.Money;
import entity.User;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for {@link SqliteUserDataAccessObject}, on an in-memory database. */
class SqliteUserDataAccessObjectTest {

  private static final Instant NOW = Instant.parse("2026-11-29T14:30:00Z");

  private final SqliteDatabase database = SqliteDatabase.openInMemory();
  private final SqliteUserDataAccessObject dataAccess = new SqliteUserDataAccessObject(database);

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  @Test
  void existsByUsername_noUsers_returnsFalse() {
    assertFalse(dataAccess.existsByUsername("alice"));
  }

  @Test
  void existsByUsername_differentCase_returnsTrue() {
    // Inputs
    save(new User("user-1", "Alice", "hash"));

    // Action / Assertion
    assertTrue(dataAccess.existsByUsername("aLiCe"));
    assertFalse(dataAccess.existsByUsername("bob"));
  }

  @Test
  void findByUsername_noUsers_returnsEmpty() {
    assertEquals(Optional.empty(), dataAccess.findByUsername("alice"));
  }

  @Test
  void findByUsername_differentCase_returnsUserWithSavedSpelling() {
    // Inputs
    User alice = new User("user-1", "Alice", "hash");
    save(alice);
    save(new User("user-2", "bob", "hash"));

    // Action / Assertion
    assertEquals(Optional.of(alice), dataAccess.findByUsername("ALICE"));
  }

  @Test
  void findByUsername_sqlInsideName_isTreatedAsText() {
    // Inputs
    save(new User("user-1", "alice", "hash"));

    // Action / Assertion
    assertEquals(Optional.empty(), dataAccess.findByUsername("' OR '1'='1"));
  }

  @Test
  void saveNewUser_newName_savesUserAccountAndDeposit() {
    // Action
    save(new User("user-1", "alice", "hash"));

    // Assertion: the deposit has one entry with two lines, and isn't linked to a trade
    assertEquals(1, count("users"));
    assertEquals(1, count("accounts WHERE user_id = 'user-1'"));
    assertEquals(1, count("journal_entries WHERE account_id = 'acc-user-1'"
        + " AND trade_id IS NULL AND posted_at_millis = " + NOW.toEpochMilli()));
    assertEquals(1, count("journal_lines WHERE line_number = 1 AND ledger_account = 'CASH'"
        + " AND side = 'DEBIT' AND amount_cents = 10000000"));
    assertEquals(1, count("journal_lines WHERE line_number = 2"
        + " AND ledger_account = 'CONTRIBUTED_CAPITAL' AND side = 'CREDIT'"
        + " AND amount_cents = 10000000"));
  }

  @Test
  void saveNewUser_sameNameInOtherCase_throwsAndSavesNothing() {
    // Inputs
    save(new User("user-1", "Alice", "hash"));

    // Action / Assertion
    assertThrows(IllegalStateException.class, () -> save(new User("user-2", "ALICE", "hash")));
    assertEquals(1, count("users"));
    assertEquals(1, count("accounts"));
    assertEquals(1, count("journal_entries"));
  }

  @Test
  void saveNewUser_depositCannotBeSaved_savesNothing() {
    // Inputs: bob's deposit reuses the id of alice's, so the last insert fails
    User alice = new User("user-1", "alice", "hash");
    save(alice);
    User bob = new User("user-2", "bob", "hash");

    // Action
    assertThrows(DatabaseException.class,
        () -> dataAccess.saveNewUser(bob, accountOf(bob), depositFor(alice)));

    // Assertion
    assertFalse(dataAccess.existsByUsername("bob"));
    assertEquals(1, count("accounts"));
    assertEquals(1, count("journal_entries"));
  }

  @Test
  void saveNewUser_repeatedUserId_isNotReportedAsTakenName() {
    // Inputs
    save(new User("user-1", "alice", "hash"));

    // Action / Assertion
    assertThrows(DatabaseException.class, () -> save(new User("user-1", "bob", "hash")));
  }

  @Test
  void saveNewUser_nullArgument_throwsAndSavesNothing() {
    // Inputs
    User alice = new User("user-1", "alice", "hash");
    Account account = accountOf(alice);
    JournalEntry deposit = depositFor(alice);

    // Action / Assertion
    assertThrows(NullPointerException.class,
        () -> dataAccess.saveNewUser(null, account, deposit));
    assertThrows(NullPointerException.class,
        () -> dataAccess.saveNewUser(alice, null, deposit));
    assertThrows(NullPointerException.class,
        () -> dataAccess.saveNewUser(alice, account, null));
    assertFalse(dataAccess.existsByUsername("alice"));
  }

  @Test
  void findByUsername_databaseReopened_stillFindsUser(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("test.db");
    User alice = new User("user-1", "alice", "hash");
    try (SqliteDatabase first = SqliteDatabase.openFile(file)) {
      new SqliteUserDataAccessObject(first).saveNewUser(
          alice, accountOf(alice), depositFor(alice));
    }

    // Action / Assertion
    try (SqliteDatabase second = SqliteDatabase.openFile(file)) {
      assertEquals(Optional.of(alice),
          new SqliteUserDataAccessObject(second).findByUsername("alice"));
    }
  }

  private void save(User user) {
    dataAccess.saveNewUser(user, accountOf(user), depositFor(user));
  }

  private static Account accountOf(User user) {
    return new Account("acc-" + user.id(), user.id());
  }

  private static JournalEntry depositFor(User user) {
    return JournalEntryFactory.forOpeningDeposit(
        "entry-" + user.id(), "acc-" + user.id(), NOW, Money.of("100000.00"));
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
