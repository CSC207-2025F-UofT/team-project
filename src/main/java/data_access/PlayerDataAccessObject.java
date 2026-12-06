package data_access;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import entity.Player;
import use_case.check_stats.CheckStatsDataAccessInterface;
import use_case.finish_round.FinishRoundDataAccessInterface;
import use_case.make_new_player.NewPlayerDataAccessInterface;

/**
 * DAO for player data implemented using a SQLite database to persist the data.
 */
public class PlayerDataAccessObject implements NewPlayerDataAccessInterface, CheckStatsDataAccessInterface,
        FinishRoundDataAccessInterface {

  private final String databasePath;
  private final Map<String, Player> accounts = new HashMap<>();

  private String currentUsername;

  /**
   * Construct this DAO for saving to and reading from a local SQLite database.
   * @param databasePath the path of the database file
   * @throws RuntimeException if there is an SQLException when accessing the database
   */
  public PlayerDataAccessObject(String databasePath) {
    this.databasePath = databasePath;

    createTableIfNeeded();
    loadPlayers();
  }

  private Connection connect() throws SQLException {
    return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
  }

  private void createTableIfNeeded() {
    String query = "CREATE TABLE IF NOT EXISTS Users"
      + "( Username TEXT PRIMARY KEY, Points INTEGER NOT NULL,"
      + "GamesPlayed INTEGER NOT NULL, Wins INTEGER NOT NULL, CurrentStreak INTEGER NOT NULL,"
      + "LongestStreak INTEGER NOT NULL, Dist1 INTEGER NOT NULL, Dist2 INTEGER NOT NULL,"
      + "Dist3 INTEGER NOT NULL, Dist4 INTEGER NOT NULL, Dist5 INTEGER NOT NULL)";
    try (Connection connection = connect();
         Statement statement = connection.createStatement()) {
      statement.execute(query);
    } catch (SQLException e) {
      throw new RuntimeException("Could not create Users table", e);
    }
  }

  /**
   * Loads all players from the database into memory.
   */
  public void loadPlayers() {
    String query = "SELECT * FROM Users";
    try (Connection connection = connect();
         Statement statement = connection.createStatement();
         ResultSet resultSet = statement.executeQuery(query)) {

      while (resultSet.next()) {
        String username = resultSet.getString("Username");
        int points = resultSet.getInt("Points");
        int gamesPlayed = resultSet.getInt("GamesPlayed");
        int wins = resultSet.getInt("Wins");
        int currentStreak = resultSet.getInt("CurrentStreak");
        int longestStreak = resultSet.getInt("LongestStreak");

        int[] guessDistribution = {
          resultSet.getInt("Dist1"),
          resultSet.getInt("Dist2"),
          resultSet.getInt("Dist3"),
          resultSet.getInt("Dist4"),
          resultSet.getInt("Dist5"),
        };

        Player player = new Player(username, points, gamesPlayed, wins,
          currentStreak, longestStreak, guessDistribution);

        accounts.put(username, player);
      }
    } catch (SQLException ex) {
      throw new RuntimeException(ex);
    }
  }

  @Override
  public void save(Player player) {
    String query = "INSERT OR REPLACE INTO Users"
      + "(Username, Points, GamesPlayed, Wins, CurrentStreak, LongestStreak, Dist1, Dist2, Dist3, Dist4, Dist5)"
      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    int[] distribution = player.getGuessDistribution();

    try (Connection connection = connect();
         PreparedStatement statement = connection.prepareStatement(query)) {

      statement.setString(1, player.getName());
      statement.setInt(2, player.getPoints());
      statement.setInt(3, player.getGamesPlayed());
      statement.setInt(4, player.getWins());
      statement.setInt(5, player.getCurrentStreak());
      statement.setInt(6, player.getLongestStreak());
      statement.setInt(7, distribution[0]);
      statement.setInt(8, distribution[1]);
      statement.setInt(9, distribution[2]);
      statement.setInt(10, distribution[3]);
      statement.setInt(11, distribution[4]);

      statement.executeUpdate();

      accounts.put(player.getName(), player);
      currentUsername = player.getName();

    } catch (SQLException ex) {
      throw new RuntimeException(ex);
    }
  }

  @Override
  public Player get(String username) {
    currentUsername = username;
    return accounts.get(username);
  }

  @Override
  public boolean existsByName(String identifier) {
    String query = "SELECT 1 FROM Users WHERE Username = ?";

    try (Connection connection = connect();
         PreparedStatement statement = connection.prepareStatement(query)) {

      statement.setString(1, identifier);

      try (ResultSet resultSet = statement.executeQuery()) {
        return resultSet.next();
      }

    } catch (SQLException ex) {
      throw new RuntimeException(ex);
    }
  }

}
