package dataaccess;

import entity.JournalEntry;
import entity.LedgerLine;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * The SQL for the {@code journal_entries} and {@code journal_lines} tables. The caller provides
 * the connection.
 */
final class JournalEntriesTable {

  /**
   * Saves a journal entry and its lines.
   *
   * @param connection the connection of the current transaction
   * @param entry the entry to save
   * @param tradeId the trade that moved the cash, or null if it wasn't a trade
   * @throws SQLException if the database fails
   */
  void insert(Connection connection, JournalEntry entry, String tradeId) throws SQLException {
    String sql =
        "INSERT INTO journal_entries (id, account_id, trade_id, description, posted_at_millis) "
            + "VALUES (?, ?, ?, ?, ?)";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, entry.id());
      statement.setString(2, entry.accountId());
      statement.setString(3, tradeId);
      statement.setString(4, entry.description());
      statement.setLong(5, entry.postedAt().toEpochMilli());
      statement.executeUpdate();
    }
    insertLines(connection, entry);
  }

  private void insertLines(Connection connection, JournalEntry entry) throws SQLException {
    String sql =
        "INSERT INTO journal_lines (entry_id, line_number, ledger_account, side, amount_cents) "
            + "VALUES (?, ?, ?, ?, ?)";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      int lineNumber = 1;
      for (LedgerLine line : entry.lines()) {
        statement.setString(1, entry.id());
        statement.setInt(2, lineNumber);
        statement.setString(3, line.account().name());
        statement.setString(4, line.side().name());
        statement.setLong(5, line.amount().toCents());
        statement.executeUpdate();
        lineNumber++;
      }
    }
  }
}
