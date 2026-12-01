package dataaccess;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The app's SQLite database: opens it, creates its tables if they are missing, and runs every
 * read and write.
 *
 * <p>There is one connection, and the methods that use it are {@code synchronized}, so only
 * one piece of work runs at a time. Use cases run in the background, and without this one
 * thread's statements could end up inside another thread's transaction.
 *
 * <p>The connection stays open until {@link #close}. That is also what keeps an in-memory
 * database alive.
 */
public final class SqliteDatabase implements AutoCloseable {

  /**
   * Which version of the tables this code needs. Raise it after changing an existing table in
   * {@code schema.sql}.
   */
  static final int SCHEMA_VERSION = 2;

  private static final String SCHEMA = "/schema.sql";

  /** The only connection. Use it only inside the {@code synchronized} methods. */
  private final Connection connection;

  /**
   * Connects to the database and creates any missing tables.
   *
   * @param name the file, or {@code :memory:}
   * @throws SQLException if the database fails
   * @throws IOException if {@code schema.sql} can't be read
   * @throws DatabaseException if the database has a different version of the tables
   */
  private SqliteDatabase(String name) throws SQLException, IOException {
    this.connection = DriverManager.getConnection("jdbc:sqlite:" + name);
    try (Statement statement = connection.createStatement()) {
      requireCurrentVersion(statement, name);
      // SQLite ignores foreign keys unless each connection turns them on.
      statement.execute("PRAGMA foreign_keys = ON");
      // executeUpdate runs every statement in the file, not only the first.
      statement.executeUpdate(readSchema());
      statement.execute("PRAGMA user_version = " + SCHEMA_VERSION);
    } catch (SQLException | IOException | RuntimeException e) {
      connection.close();
      throw e;
    }
  }

  /**
   * Opens the database in a file, creating the file, its folder and the tables if they don't
   * exist yet.
   *
   * @param file where the database is kept
   * @return the open database
   * @throws DatabaseException if the file can't be created, isn't a database, or was made by a
   *     version of the app with different tables
   */
  public static SqliteDatabase openFile(Path file) {
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      return new SqliteDatabase(file.toString());
    } catch (SQLException | IOException e) {
      throw new DatabaseException("Could not open the database " + file.toAbsolutePath(), e);
    }
  }

  /**
   * Opens an empty database in memory, for tests. It disappears when it is closed.
   *
   * @return the open database
   * @throws DatabaseException if it can't be opened
   */
  static SqliteDatabase openInMemory() {
    try {
      return new SqliteDatabase(":memory:");
    } catch (SQLException | IOException e) {
      throw new DatabaseException("Could not open an in-memory database", e);
    }
  }

  /**
   * Runs work that only reads.
   *
   * @param work what to read
   * @param <T> the type of the result
   * @return what the work returned
   * @throws DatabaseException if the database fails
   */
  synchronized <T> T read(SqlQuery<T> work) {
    try {
      return work.run(connection);
    } catch (SQLException e) {
      throw new DatabaseException("Could not read from the database", e);
    }
  }

  /**
   * Runs work that writes, all-or-nothing: if it finishes, all its changes are saved, and if
   * it throws anything, none of them are.
   *
   * @param work what to write
   * @throws DatabaseException if the database fails, or if this is called from inside another
   *     transaction; nothing is saved
   */
  synchronized void inTransaction(SqlUpdate work) {
    try {
      // The inner commit would save the outer transaction's work before it has finished.
      if (!connection.getAutoCommit()) {
        throw new DatabaseException("A transaction can't be started inside another one");
      }
      connection.setAutoCommit(false);
      try {
        work.run(connection);
        connection.commit();
      } catch (SQLException | RuntimeException | Error e) {
        rollBack(e);
        throw e;
      }
      connection.setAutoCommit(true);
    } catch (SQLException e) {
      throw new DatabaseException("Could not save to the database", e);
    }
  }

  /**
   * Closes the database. Everything already saved stays in its file.
   *
   * @throws DatabaseException if it can't be closed
   */
  @Override
  public synchronized void close() {
    try {
      connection.close();
    } catch (SQLException e) {
      throw new DatabaseException("Could not close the database", e);
    }
  }

  /**
   * Undoes the current transaction.
   *
   * @param failure why it is being undone; gets any problem met here added to it
   */
  private void rollBack(Throwable failure) {
    try {
      connection.rollback();
      // Only after a rollback that worked: turning autocommit on saves whatever is pending.
      connection.setAutoCommit(true);
    } catch (SQLException e) {
      failure.addSuppressed(e);
      closeAfter(failure);
    }
  }

  /**
   * Closes the connection when a rollback failed. SQLite drops unsaved changes on close, so
   * nothing is half-saved, and later work fails instead of running in a broken transaction.
   */
  private void closeAfter(Throwable failure) {
    try {
      connection.close();
    } catch (SQLException e) {
      failure.addSuppressed(e);
    }
  }

  /** Checks that the database is new (version 0) or has the tables this code needs. */
  private static void requireCurrentVersion(Statement statement, String name)
      throws SQLException {
    int version;
    try (ResultSet rows = statement.executeQuery("PRAGMA user_version")) {
      rows.next();
      version = rows.getInt(1);
    }
    if (version != 0 && version != SCHEMA_VERSION) {
      throw new DatabaseException("The database " + name
          + " was made by a different version of the app. Delete it to start again.");
    }
  }

  private static String readSchema() throws IOException {
    try (InputStream in = SqliteDatabase.class.getResourceAsStream(SCHEMA)) {
      if (in == null) {
        throw new IOException("Missing resource " + SCHEMA);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  /**
   * Work that reads from the database.
   *
   * @param <T> the type of the result
   */
  @FunctionalInterface
  interface SqlQuery<T> {

    /**
     * Reads, using the given connection.
     *
     * @param connection the database's connection
     * @return the result
     * @throws SQLException if the database fails
     */
    T run(Connection connection) throws SQLException;
  }

  /** Work that writes to the database. */
  @FunctionalInterface
  interface SqlUpdate {

    /**
     * Writes, using the given connection.
     *
     * @param connection the database's connection, with a transaction started
     * @throws SQLException if the database fails
     */
    void run(Connection connection) throws SQLException;
  }
}
