package dataaccess;

import entity.EntrySide;
import entity.JournalEntry;
import entity.LedgerAccount;
import entity.LedgerLine;
import entity.Money;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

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

  /**
   * Returns every entry of an account with its lines, in the order they were saved.
   *
   * @param connection the connection to read with
   * @param accountId the account whose entries are wanted
   * @return the entries, or an empty list if there are none
   * @throws SQLException if the database fails
   */
  List<JournalEntry> findByAccountId(Connection connection, String accountId)
      throws SQLException {
    // rowid is SQLite's own row number, which goes up with each insert.
    String sql =
        "SELECT e.id, e.description, e.posted_at_millis, l.ledger_account, l.side, l.amount_cents "
            + "FROM journal_entries e JOIN journal_lines l ON l.entry_id = e.id "
            + "WHERE e.account_id = ? "
            + "ORDER BY e.rowid, l.line_number";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, accountId);
      try (ResultSet rows = statement.executeQuery()) {
        return readEntries(rows, accountId);
      }
    }
  }

  /** Turns the joined rows, one per line, into entries. An entry's rows are next to each other. */
  private static List<JournalEntry> readEntries(ResultSet rows, String accountId)
      throws SQLException {
    List<JournalEntry> entries = new ArrayList<>();
    boolean hasRow = rows.next();
    while (hasRow) {
      String entryId = rows.getString("id");
      String description = rows.getString("description");
      Instant postedAt = Instant.ofEpochMilli(rows.getLong("posted_at_millis"));
      List<LedgerLine> lines = new ArrayList<>();
      while (hasRow && rows.getString("id").equals(entryId)) {
        lines.add(readLine(rows));
        hasRow = rows.next();
      }
      entries.add(new JournalEntry(entryId, accountId, description, postedAt, lines));
    }
    return entries;
  }

  private static LedgerLine readLine(ResultSet rows) throws SQLException {
    return new LedgerLine(
        LedgerAccount.valueOf(rows.getString("ledger_account")),
        EntrySide.valueOf(rows.getString("side")),
        Money.ofCents(rows.getLong("amount_cents")));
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
