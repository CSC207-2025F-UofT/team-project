package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Provides database connections and initialises the SQLite schema.
 */
public final class DatabaseManager {
  /** JDBC URL for the SQLite database. */
  private final String url;

  /**
   * Creates a database manager for the specified SQLite file.
   *
    * @param databaseFilePath the path to the SQLite database file
   */
  public DatabaseManager(final String databaseFilePath) {
    this.url = "jdbc:sqlite:" + databaseFilePath;
  }

  /**
   * Opens a database connection with foreign key enforcement enabled.
   *
   * @return an open database connection
   * @throws SQLException if a connection cannot be established
   */
  public Connection connect() throws SQLException {
    Connection connection = DriverManager.getConnection(url);
    try (Statement statement = connection.createStatement()) {
      statement.execute("PRAGMA foreign_keys = ON");
    }
    return connection;
  }

  /**
   * Creates the database tables and indexes if they do not already exist.
   */
  public void initSchema() {
    try (Connection connection = connect();
        Statement statement = connection.createStatement()) {
      statement.execute(
          "CREATE TABLE IF NOT EXISTS documents ("
              + "id TEXT PRIMARY KEY,"
              + "title TEXT NOT NULL,"
              + "pdf_path TEXT NOT NULL,"
              + "page_count INTEGER NOT NULL"
              + ")");
      statement.execute(
          "CREATE TABLE IF NOT EXISTS annotations ("
              + "id TEXT PRIMARY KEY,"
              + "document_id TEXT NOT NULL REFERENCES documents(id) "
              + "ON DELETE CASCADE,"
              + "page INTEGER NOT NULL,"
              + "x REAL, y REAL, width REAL, height REAL,"
              + "latex TEXT NOT NULL,"
              + "kind TEXT NOT NULL,"
              + "refers_to TEXT REFERENCES annotations(id),"
              + "start_glyph INTEGER, end_glyph INTEGER"
              + ")");
      // Databases created before highlights existed lack the glyph range columns.
      addColumnIfMissing(statement, "annotations", "start_glyph", "INTEGER");
      addColumnIfMissing(statement, "annotations", "end_glyph", "INTEGER");
      statement.execute(
          "CREATE INDEX IF NOT EXISTS idx_ann_doc_page "
              + "ON annotations(document_id, page)");
      statement.execute(
          "CREATE INDEX IF NOT EXISTS idx_ann_refers "
              + "ON annotations(refers_to)");
    } catch (SQLException exception) {
      throw new RuntimeException(
          "Could not initialise database at " + url + ": " + exception.getMessage(), exception);
    }
  }

  /**
   * Adds a nullable column to an existing table unless the table already has it.
   *
   * @param statement statement on an open connection
   * @param table table name
   * @param column column name
   * @param type SQLite column type
   * @throws SQLException if the table cannot be inspected or altered
   */
  private static void addColumnIfMissing(
      final Statement statement, final String table, final String column, final String type)
      throws SQLException {
    try (ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
      while (columns.next()) {
        if (column.equalsIgnoreCase(columns.getString("name"))) {
          return;
        }
      }
    }
    statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
  }
}
