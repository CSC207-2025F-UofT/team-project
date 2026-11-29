package dataaccess;

import entity.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** The SQL for the {@code accounts} table. The caller provides the connection. */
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
}
