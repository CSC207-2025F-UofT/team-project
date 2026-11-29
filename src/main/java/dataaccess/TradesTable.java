package dataaccess;

import entity.Trade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** The SQL for the {@code trades} table. The caller provides the connection. */
final class TradesTable {

  /**
   * Saves a trade. Its account, ticker and quantity aren't saved again: they are its order's.
   *
   * @param connection the connection of the current transaction
   * @param trade the trade to save
   * @param orderId the order it filled
   * @throws SQLException if the database fails
   */
  void insert(Connection connection, Trade trade, String orderId) throws SQLException {
    String sql =
        "INSERT INTO trades (id, order_id, price_per_share_cents, sold_at_millis) "
            + "VALUES (?, ?, ?, ?)";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, trade.id());
      statement.setString(2, orderId);
      statement.setLong(3, trade.pricePerShare().toCents());
      statement.setLong(4, trade.soldAt().toEpochMilli());
      statement.executeUpdate();
    }
  }
}
