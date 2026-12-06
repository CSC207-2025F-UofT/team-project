package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.Account;
import entity.JournalEntryFactory;
import entity.Money;
import entity.User;
import entity.Watchlist;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for {@link SqliteWatchlistDataAccessObject}. */
class SqliteWatchlistDataAccessObjectTest {

  @Test
  void find_nothingSaved_isEmpty() {
    try (SqliteDatabase database = withAlice(SqliteDatabase.openInMemory())) {
      assertEquals(List.of(),
          new SqliteWatchlistDataAccessObject(database).findWatchlist("user-1").tickers());
    }
  }

  @Test
  void save_thenFind_keepsTheOrder() {
    try (SqliteDatabase database = withAlice(SqliteDatabase.openInMemory())) {
      SqliteWatchlistDataAccessObject dataAccess = new SqliteWatchlistDataAccessObject(database);

      dataAccess.saveWatchlist("user-1", new Watchlist(List.of("MSFT", "AAPL", "GOOGL")));

      assertEquals(List.of("MSFT", "AAPL", "GOOGL"),
          dataAccess.findWatchlist("user-1").tickers());
    }
  }

  @Test
  void save_again_replacesTheOldList() {
    try (SqliteDatabase database = withAlice(SqliteDatabase.openInMemory())) {
      SqliteWatchlistDataAccessObject dataAccess = new SqliteWatchlistDataAccessObject(database);
      dataAccess.saveWatchlist("user-1", new Watchlist(List.of("MSFT", "AAPL")));

      dataAccess.saveWatchlist("user-1", new Watchlist(List.of("AAPL")));

      assertEquals(List.of("AAPL"), dataAccess.findWatchlist("user-1").tickers());
    }
  }

  @Test
  void save_unknownUser_throwsAndSavesNothing() {
    try (SqliteDatabase database = withAlice(SqliteDatabase.openInMemory())) {
      SqliteWatchlistDataAccessObject dataAccess = new SqliteWatchlistDataAccessObject(database);

      assertThrows(DatabaseException.class,
          () -> dataAccess.saveWatchlist("nobody", new Watchlist(List.of("AAPL"))));
      assertEquals(List.of(), dataAccess.findWatchlist("nobody").tickers());
    }
  }

  @Test
  void save_thenReopenTheFile_listIsStillThere(@TempDir Path folder) {
    Path file = folder.resolve("papertrade.db");
    try (SqliteDatabase database = withAlice(SqliteDatabase.openFile(file))) {
      new SqliteWatchlistDataAccessObject(database)
          .saveWatchlist("user-1", new Watchlist(List.of("AAPL", "MSFT")));
    }

    try (SqliteDatabase reopened = SqliteDatabase.openFile(file)) {
      assertEquals(List.of("AAPL", "MSFT"),
          new SqliteWatchlistDataAccessObject(reopened).findWatchlist("user-1").tickers());
    }
  }

  private static SqliteDatabase withAlice(SqliteDatabase database) {
    Instant now = Instant.parse("2026-11-29T14:30:00Z");
    new SqliteUserDataAccessObject(database).saveNewUser(
        new User("user-1", "alice", "hash"), new Account("acc-1", "user-1"),
        JournalEntryFactory.forOpeningDeposit("entry-0", "acc-1", now, Money.of("100000.00")));
    return database;
  }
}
