package dataaccess;

import entity.Money;
import entity.Order;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import usecase.buy.DuplicateOrderException;

/** The SQL for the {@code orders} table. The caller provides the connection. */
final class OrdersTable {

  /**
   * Saves a new order. The primary key is what refuses a repeated id.
   *
   * @param connection the connection of the current transaction
   * @param order the order to save
   * @throws DuplicateOrderException if an order with the same id was already saved
   * @throws SQLException if the database fails
   */
  void insert(Connection connection, Order order) throws SQLException {
    String sql =
        "INSERT INTO orders "
            + "(id, account_id, ticker, side, type, quantity, limit_price_cents, status) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO NOTHING";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, order.getId());
      statement.setString(2, order.getAccountId());
      statement.setString(3, order.getTicker());
      statement.setString(4, order.getSide().name());
      statement.setString(5, order.getType().name());
      statement.setLong(6, order.getAmount());
      Money limitPrice = order.getLimitPrice();
      if (limitPrice == null) {
        statement.setNull(7, Types.INTEGER);
      } else {
        statement.setLong(7, limitPrice.toCents());
      }
      statement.setString(8, order.getStatus().name());
      if (statement.executeUpdate() == 0) {
        throw new DuplicateOrderException(order.getId());
      }
    }
  }

  /**
   * Checks whether an order with this id was saved.
   *
   * @param connection the connection to read with
   * @param orderId the order id to look for
   * @return {@code true} if an order with this id exists
   * @throws SQLException if the database fails
   */
  boolean existsById(Connection connection, String orderId) throws SQLException {
    String sql = "SELECT 1 FROM orders WHERE id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, orderId);
      try (ResultSet rows = statement.executeQuery()) {
        return rows.next();
      }
    }
  }
}
