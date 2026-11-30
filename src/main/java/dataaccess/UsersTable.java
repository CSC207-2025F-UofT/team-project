package dataaccess;

import entity.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** The SQL for the {@code users} table. The caller provides the connection. */
final class UsersTable {

  /**
   * Saves a new user.
   *
   * @param connection the connection of the current transaction
   * @param user the user to save
   * @throws IllegalStateException if the username is taken, ignoring case
   * @throws SQLException if the database fails
   */
  void insert(Connection connection, User user) throws SQLException {
    String sql =
        "INSERT INTO users (id, username, password_hash) VALUES (?, ?, ?) "
            + "ON CONFLICT (username) DO NOTHING";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, user.id());
      statement.setString(2, user.username());
      statement.setString(3, user.passwordHash());
      if (statement.executeUpdate() == 0) {
        throw new IllegalStateException("Username already taken: " + user.username());
      }
    }
  }

  /**
   * Finds the user with this username. The column is declared {@code COLLATE NOCASE}, so case
   * is ignored.
   *
   * @param connection the connection to read with
   * @param username the username to look for
   * @return the user, or empty if nobody has that username
   * @throws SQLException if the database fails
   */
  Optional<User> findByUsername(Connection connection, String username) throws SQLException {
    String sql = "SELECT id, username, password_hash FROM users WHERE username = ?";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, username);
      try (ResultSet rows = statement.executeQuery()) {
        if (!rows.next()) {
          return Optional.empty();
        }
        return Optional.of(new User(
            rows.getString("id"), rows.getString("username"), rows.getString("password_hash")));
      }
    }
  }
}
