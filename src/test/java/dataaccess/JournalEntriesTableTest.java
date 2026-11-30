package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Account;
import entity.EntrySide;
import entity.JournalEntry;
import entity.JournalEntryFactory;
import entity.LedgerAccount;
import entity.LedgerLine;
import entity.Money;
import entity.User;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for {@link JournalEntriesTable}, on an in-memory database. */
class JournalEntriesTableTest {

  private static final Instant NOW = Instant.parse("2026-11-29T14:30:00Z");

  private final SqliteDatabase database = SqliteDatabase.openInMemory();
  private final JournalEntriesTable table = new JournalEntriesTable();

  @BeforeEach
  void saveAccounts() {
    database.inTransaction(connection -> {
      new UsersTable().insert(connection, new User("user-1", "alice", "hash"));
      new UsersTable().insert(connection, new User("user-2", "bob", "hash"));
      new AccountsTable().insert(connection, new Account("acc-1", "user-1"));
      new AccountsTable().insert(connection, new Account("acc-2", "user-2"));
    });
  }

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  @Test
  void findByAccountId_noEntries_returnsEmptyList() {
    assertEquals(List.of(), find("acc-1"));
  }

  @Test
  void findByAccountId_savedEntries_returnsThemAsTheyWereSaved() {
    // Inputs: three lines, so grouping the rows by entry is tested too
    JournalEntry deposit = deposit("entry-1", "acc-1", NOW);
    JournalEntry buy = new JournalEntry("entry-2", "acc-1", "Buy 10 AAPL", NOW, List.of(
        new LedgerLine(LedgerAccount.INVESTMENTS_AT_COST, EntrySide.DEBIT, Money.of("1500.00")),
        new LedgerLine(LedgerAccount.COMMISSION_EXPENSE, EntrySide.DEBIT, Money.of("1.00")),
        new LedgerLine(LedgerAccount.CASH, EntrySide.CREDIT, Money.of("1501.00"))));
    save(deposit);
    save(buy);

    // Action / Assertion
    assertEquals(List.of(deposit, buy), find("acc-1"));
  }

  @Test
  void findByAccountId_sameTimeAndIdsOutOfOrder_returnsInSavedOrder() {
    // Inputs: neither the time nor the id gives the order they were saved in
    JournalEntry first = deposit("entry-z", "acc-1", NOW);
    JournalEntry second = deposit("entry-a", "acc-1", NOW);
    save(first);
    save(second);

    // Action / Assertion
    assertEquals(List.of(first, second), find("acc-1"));
  }

  @Test
  void findByAccountId_twoAccounts_returnsOnlyThatAccountsEntries() {
    // Inputs
    JournalEntry alices = deposit("entry-1", "acc-1", NOW);
    JournalEntry bobs = deposit("entry-2", "acc-2", NOW);
    save(alices);
    save(bobs);

    // Action / Assertion
    assertEquals(List.of(bobs), find("acc-2"));
  }

  private void save(JournalEntry entry) {
    database.inTransaction(connection -> table.insert(connection, entry, null));
  }

  private List<JournalEntry> find(String accountId) {
    return database.read(connection -> table.findByAccountId(connection, accountId));
  }

  private static JournalEntry deposit(String id, String accountId, Instant when) {
    return JournalEntryFactory.forOpeningDeposit(id, accountId, when, Money.of("100000.00"));
  }
}
