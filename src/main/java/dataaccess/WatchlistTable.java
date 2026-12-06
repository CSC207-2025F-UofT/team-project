package dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The SQL for the {@code watchlist} table. The caller provides the connection. */
final class WatchlistTable {

  /**
   * Returns a user's tickers in the order they were added.
   *
   * @param connection the connection to read with
   * @param userId the user whose list is wanted
   * @return the tickers, oldest first; empty if there are none
   * @throws SQLException if the database fails
   */
  List<String> findTickers(Connection connection, String userId) throws SQLException {
    String sql = "SELECT ticker FROM watchlist WHERE user_id = ? ORDER BY position";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, userId);
      try (ResultSet rows = statement.executeQuery()) {
        List<String> tickers = new ArrayList<>();
        while (rows.next()) {
          tickers.add(rows.getString("ticker"));
        }
        return tickers;
      }
    }
  }

  /**
   * Replaces a user's tickers. Call it inside a transaction, so the old list isn't lost if
   * saving the new one fails.
   *
   * @param connection the connection of the current transaction
   * @param userId the user whose list is saved
   * @param tickers the tickers, oldest first
   * @throws SQLException if the database fails
   */
  void replaceTickers(Connection connection, String userId, List<String> tickers)
      throws SQLException {
    try (PreparedStatement delete =
        connection.prepareStatement("DELETE FROM watchlist WHERE user_id = ?")) {
      delete.setString(1, userId);
      delete.executeUpdate();
    }
    String sql = "INSERT INTO watchlist (user_id, ticker, position) VALUES (?, ?, ?)";
    try (PreparedStatement insert = connection.prepareStatement(sql)) {
      for (int i = 0; i < tickers.size(); i++) {
        insert.setString(1, userId);
        insert.setString(2, tickers.get(i));
        insert.setInt(3, i + 1);
        insert.addBatch();
      }
      insert.executeBatch();
    }
  }
}
