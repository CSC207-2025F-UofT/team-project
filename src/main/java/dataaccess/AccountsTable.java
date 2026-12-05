package dataaccess;

import entity.Account;
import entity.Money;
import entity.Position;
import entity.Trade;
import entity.TradeException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The SQL for the {@code accounts} and {@code positions} tables. The caller provides the
 * connection.
 */
final class AccountsTable {

  /**
   * Saves a new account, which holds no positions yet.
   *
   * @param connection the connection of the current transaction
   * @param account the account to save
   * @throws SQLException if the database fails
   */
  void insert(Connection connection, Account account) throws SQLException {
    String sql = "INSERT INTO accounts (id, user_id) VALUES (?, ?)";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, account.getId());
      statement.setString(2, account.getUserId());
      statement.executeUpdate();
    }
  }

  /**
   * Finds a user's account, with the positions it holds.
   *
   * @param connection the connection to read with
   * @param userId the user whose account is wanted
   * @return the account, or empty if the user has none
   * @throws SQLException if the database fails
   */
  Optional<Account> findByUserId(Connection connection, String userId) throws SQLException {
    // LEFT JOIN, because an account with no positions must still give a row.
    String sql =
        "SELECT a.id, p.ticker, p.quantity, p.total_cost_cents "
            + "FROM accounts a LEFT JOIN positions p ON p.account_id = a.id "
            + "WHERE a.user_id = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, userId);
      try (ResultSet rows = statement.executeQuery()) {
        if (!rows.next()) {
          return Optional.empty();
        }
        String accountId = rows.getString("id");
        List<Position> positions = new ArrayList<>();
        do {
          String ticker = rows.getString("ticker");
          // Null in the only row of an account with no positions.
          if (ticker != null) {
            positions.add(new Position(
                ticker, rows.getLong("quantity"), Money.ofCents(rows.getLong("total_cost_cents"))));
          }
        } while (rows.next());
        return Optional.of(new Account(accountId, userId, positions));
      }
    }
  }

  /**
   * Adds the shares bought in a trade to the account's position in that ticker, creating the
   * position if the account doesn't hold the ticker yet.
   *
   * @param connection the connection of the current transaction
   * @param accountId the account that bought the shares
   * @param trade the trade that bought them
   * @throws SQLException if the database fails
   */
  void addShares(Connection connection, String accountId, Trade trade) throws SQLException {
    // "quantity" is what the account already holds; "excluded.quantity" is what it just bought.
    String sql =
        "INSERT INTO positions (account_id, ticker, quantity, total_cost_cents) "
            + "VALUES (?, ?, ?, ?) "
            + "ON CONFLICT (account_id, ticker) DO UPDATE SET "
            + "quantity = quantity + excluded.quantity, "
            + "total_cost_cents = total_cost_cents + excluded.total_cost_cents";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, accountId);
      statement.setString(2, trade.ticker());
      statement.setLong(3, trade.quantity());
      statement.setLong(4, trade.total().toCents());
      statement.executeUpdate();
    }
  }

  /**
   * Takes the shares sold in a trade, and the cost the sale's ledger entry records, off the
   * account's position in that ticker. The row is deleted when no shares are left.
   *
   * @param connection the connection of the current transaction
   * @param accountId the account that sold the shares
   * @param trade the trade that sold them
   * @param costRemoved the cost of the shares sold, from the sale's journal entry
   * @throws TradeException if the account holds none of the ticker or fewer shares than sold,
   *     or the cost doesn't fit the position
   * @throws SQLException if the database fails
   */
  void removeShares(Connection connection, String accountId, Trade trade, Money costRemoved)
      throws SQLException {
    Position position = findPosition(connection, accountId, trade.ticker());
    if (position == null) {
      throw new TradeException(TradeException.Reason.SELLER_DOES_NOT_HOLD_TICKER,
          "Seller does not hold any positions with ticker.");
    }
    if (position.getQuantity() < trade.quantity()) {
      throw new TradeException(TradeException.Reason.SELL_LESS_THAN_HELD,
          "Seller does not hold enough stocks");
    }
    try {
      position.removeSharesAtCost(trade.quantity(), costRemoved);
    } catch (IllegalArgumentException e) {
      throw new TradeException(TradeException.Reason.COST_DOESNT_MATCH, e.getMessage());
    }
    if (position.isEmpty()) {
      String sql = "DELETE FROM positions WHERE account_id = ? AND ticker = ?";
      try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, accountId);
        statement.setString(2, trade.ticker());
        statement.executeUpdate();
      }
      return;
    }
    String sql = "UPDATE positions SET quantity = ?, total_cost_cents = ? "
        + "WHERE account_id = ? AND ticker = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, position.getQuantity());
      statement.setLong(2, position.getTotalCost().toCents());
      statement.setString(3, accountId);
      statement.setString(4, trade.ticker());
      statement.executeUpdate();
    }
  }

  /** Reads one position, or returns null if the account holds none of the ticker. */
  private static Position findPosition(Connection connection, String accountId, String ticker)
      throws SQLException {
    String sql = "SELECT quantity, total_cost_cents FROM positions "
        + "WHERE account_id = ? AND ticker = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, accountId);
      statement.setString(2, ticker);
      try (ResultSet rows = statement.executeQuery()) {
        if (!rows.next()) {
          return null;
        }
        return new Position(
            ticker, rows.getLong("quantity"), Money.ofCents(rows.getLong("total_cost_cents")));
      }
    }
  }
}
