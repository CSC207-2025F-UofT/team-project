package dataaccess;

import entity.Money;
import entity.OrderSide;
import entity.Trade;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import usecase.tradehistory.TradeHistoryFilter;

/** The SQL for the {@code trades} table. The caller provides the connection. */
final class TradesTable {

  /**
   * Saves a trade. Its account, side, ticker and quantity aren't saved again: they are its order's.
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

  /**
   * Finds an account's trades that match a filter, in the order they were saved.
   *
   * @param connection the connection to read with
   * @param filter the account, and the optional ticker and date limits
   * @return the matching trades, or an empty list if there are none
   * @throws SQLException if the database fails
   */
  List<Trade> find(Connection connection, TradeHistoryFilter filter) throws SQLException {
    // "? IS NULL OR ..." turns a condition off when its value is null. Numbered parameters
    // (?1, ?2, ...) let each value be used twice.
    String sql =
        "SELECT t.id, t.price_per_share_cents, t.sold_at_millis, "
            + "o.account_id, o.ticker, o.side, o.quantity "
            + "FROM trades t JOIN orders o ON o.id = t.order_id "
            + "WHERE o.account_id = ?1 "
            + "AND (?2 IS NULL OR o.ticker = ?2) "
            + "AND (?3 IS NULL OR t.sold_at_millis >= ?3) "
            + "AND (?4 IS NULL OR t.sold_at_millis < ?4) "
            + "ORDER BY t.rowid";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, filter.accountId());
      statement.setString(2, filter.ticker());
      statement.setObject(3, millisOrNull(filter.from()));
      statement.setObject(4, millisOrNull(filter.toExclusive()));
      try (ResultSet rows = statement.executeQuery()) {
        List<Trade> found = new ArrayList<>();
        while (rows.next()) {
          found.add(readTrade(rows));
        }
        return found;
      }
    }
  }

  private static Trade readTrade(ResultSet rows) throws SQLException {
    return new Trade(
        rows.getString("ticker"),
        OrderSide.valueOf(rows.getString("side")),
        rows.getLong("quantity"),
        Money.ofCents(rows.getLong("price_per_share_cents")),
        Instant.ofEpochMilli(rows.getLong("sold_at_millis")),
        rows.getString("account_id"),
        rows.getString("id"));
  }

  private static Long millisOrNull(Instant instant) {
    return instant == null ? null : instant.toEpochMilli();
  }
}
