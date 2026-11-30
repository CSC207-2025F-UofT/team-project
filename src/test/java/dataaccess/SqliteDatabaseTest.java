package dataaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for {@link SqliteDatabase}: opening it, and all-or-nothing transactions. */
class SqliteDatabaseTest {

  private static final String ALICE = "INSERT INTO users VALUES ('user-1', 'alice', 'hash')";
  private static final String BOB = "INSERT INTO users VALUES ('user-2', 'bob', 'hash')";

  private final SqliteDatabase database = SqliteDatabase.openInMemory();

  @AfterEach
  void closeDatabase() {
    database.close();
  }

  @Test
  void openInMemory_newDatabase_enforcesForeignKeys() {
    // Action / Assertion: there is no user-9
    assertThrows(DatabaseException.class, () -> database.inTransaction(
        connection -> execute(connection, "INSERT INTO accounts VALUES ('acc-1', 'user-9')")));
  }

  @Test
  void inTransaction_workFinishes_savesEverything() {
    // Action
    database.inTransaction(connection -> {
      execute(connection, ALICE);
      execute(connection, BOB);
    });

    // Assertion
    assertEquals(2, countUsers(database));
  }

  @Test
  void inTransaction_statementFailsHalfway_savesNothing() {
    // Action: the second insert repeats the primary key
    DatabaseException failure = assertThrows(DatabaseException.class,
        () -> database.inTransaction(connection -> {
          execute(connection, ALICE);
          execute(connection, ALICE);
        }));

    // Assertion
    assertTrue(failure.getCause() instanceof SQLException);
    assertEquals(0, countUsers(database));
  }

  @Test
  void inTransaction_workThrowsRuntimeException_savesNothingAndPassesItOn() {
    // Inputs
    RuntimeException failure = new IllegalArgumentException("stop here");

    // Action
    RuntimeException thrown = assertThrows(RuntimeException.class,
        () -> database.inTransaction(connection -> {
          execute(connection, ALICE);
          throw failure;
        }));

    // Assertion
    assertSame(failure, thrown);
    assertEquals(0, countUsers(database));
  }

  @Test
  void inTransaction_afterFailedOne_savesNormally() {
    // Inputs
    assertThrows(DatabaseException.class, () -> database.inTransaction(connection -> {
      execute(connection, ALICE);
      execute(connection, ALICE);
    }));

    // Action
    database.inTransaction(connection -> execute(connection, BOB));

    // Assertion
    assertEquals(1, countUsers(database));
  }

  @Test
  void inTransaction_insideAnotherTransaction_savesNothing() {
    // Action
    assertThrows(DatabaseException.class, () -> database.inTransaction(connection -> {
      execute(connection, ALICE);
      database.inTransaction(inner -> execute(inner, BOB));
    }));

    // Assertion: the database still works afterwards
    assertEquals(0, countUsers(database));
  }

  @Test
  void inTransaction_rollbackFails_savesNothingAndRefusesLaterWork(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("test.db");
    SqliteDatabase broken = SqliteDatabase.openFile(file);

    // Action: ending the transaction inside the work leaves nothing to commit or roll back
    assertThrows(DatabaseException.class, () -> broken.inTransaction(connection -> {
      execute(connection, ALICE);
      execute(connection, "ROLLBACK");
      throw new SQLException("disk full");
    }));

    // Assertion
    assertThrows(DatabaseException.class, () -> countUsers(broken));
    try (SqliteDatabase reopened = SqliteDatabase.openFile(file)) {
      assertEquals(0, countUsers(reopened));
    }
  }

  @Test
  void inTransaction_manyThreads_savesEveryOne() throws Exception {
    // Inputs
    int threads = 8;
    ExecutorService pool = Executors.newFixedThreadPool(threads);

    // Action
    List<? extends Future<?>> results = IntStream.range(0, threads)
        .mapToObj(i -> pool.submit(() -> database.inTransaction(connection -> execute(
            connection, "INSERT INTO users VALUES ('user-" + i + "', 'name" + i + "', 'h')"))))
        .toList();
    for (Future<?> result : results) {
      result.get(5, TimeUnit.SECONDS);
    }
    pool.shutdown();

    // Assertion
    assertEquals(threads, countUsers(database));
  }

  @Test
  void openFile_missingFolder_createsFolderAndFile(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("data").resolve("test.db");

    // Action
    SqliteDatabase.openFile(file).close();

    // Assertion
    assertTrue(Files.exists(file));
  }

  @Test
  void openFile_closedAndReopened_keepsWhatWasSaved(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("test.db");
    try (SqliteDatabase first = SqliteDatabase.openFile(file)) {
      first.inTransaction(connection -> execute(connection, ALICE));
    }

    // Action / Assertion
    try (SqliteDatabase second = SqliteDatabase.openFile(file)) {
      assertEquals(1, countUsers(second));
    }
  }

  @Test
  void openFile_ordinaryTextFile_throws(@TempDir Path folder) throws IOException {
    // Inputs
    Path file = Files.writeString(folder.resolve("notes.txt"), "not a database".repeat(100));

    // Action / Assertion
    assertThrows(DatabaseException.class, () -> SqliteDatabase.openFile(file));
  }

  @Test
  void openFile_otherSchemaVersion_throwsAndLeavesFileAlone(@TempDir Path folder) {
    // Inputs
    Path file = folder.resolve("test.db");
    int otherVersion = SqliteDatabase.SCHEMA_VERSION + 1;
    try (SqliteDatabase first = SqliteDatabase.openFile(file)) {
      first.inTransaction(
          connection -> execute(connection, "PRAGMA user_version = " + otherVersion));
    }

    // Action
    DatabaseException failure =
        assertThrows(DatabaseException.class, () -> SqliteDatabase.openFile(file));

    // Assertion
    assertTrue(failure.getMessage().contains(file.toString()));
    assertTrue(Files.exists(file));
  }

  @Test
  void read_closedDatabase_throwsDatabaseException() {
    // Inputs
    database.close();

    // Action / Assertion
    DatabaseException failure =
        assertThrows(DatabaseException.class, () -> countUsers(database));
    // Sign-up reads IllegalStateException as "username taken", so this must not be one.
    assertFalse(IllegalStateException.class.isInstance(failure));
  }

  private static long countUsers(SqliteDatabase database) {
    return database.read(connection -> number(connection, "SELECT COUNT(*) FROM users"));
  }

  private static void execute(Connection connection, String sql) throws SQLException {
    try (Statement statement = connection.createStatement()) {
      statement.executeUpdate(sql);
    }
  }

  private static long number(Connection connection, String sql) throws SQLException {
    try (Statement statement = connection.createStatement();
        ResultSet rows = statement.executeQuery(sql)) {
      rows.next();
      return rows.getLong(1);
    }
  }
}
