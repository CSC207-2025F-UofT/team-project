package data_access;

import entity.Player;
import entity.PlayerFactory;
import use_case.make_new_player.NewPlayerDataAccessInterface;

import java.io.*;
import java.sql.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO for player data implemented using a File to persist the data.
 */
public class PlayerDataAccessObject implements NewPlayerDataAccessInterface {
//    private static final String HEADER = "username";

//    private final File csvFile;
//    private final Map<String, Integer> headers = new LinkedHashMap<>();
//    private final Map<String, Player> accounts = new HashMap<>();

    private final String databasePath;
    private final Map<String, Player> accounts = new HashMap<>();

    private String currentUsername;

    /**
     * Construct this DAO for saving to and reading from a local file.
     * @param databasePath the path of the file to save to
     * @throws RuntimeException if there is an IOException when accessing the file
     */
    public PlayerDataAccessObject(String databasePath, ) {
        this.databasePath = databasePath;

        loadPlayers();

//        if (csvFile.length() == 0) {
//            save();
//        }
//        else {
//            try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
//                final String header = reader.readLine();
//
//                if (!header.equals(HEADER)) {
//                    throw new RuntimeException(String.format("header should be%n: %s%n but was:%n%s", HEADER, header));
//                }
//
//                String row;
//                while ((row = reader.readLine()) != null) {
//                    final String username = row;
//                    final Player player = playerFactory.create(username);
//                    accounts.put(username, player);
//                }
//            }
//            catch (IOException ex) {
//                throw new RuntimeException(ex);
//            }
//        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:sqlite:" + databasePath);
    }

    public void loadPlayers(){
        String query = "SELECT * FROM Users";
        try(Connection connection = connect();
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
                        resultSet.getInt("Dist5")
                };

                Player player = new Player(username, points, gamesPlayed, wins,
                        currentStreak, longestStreak, guessDistribution);

                accounts.put(username, player);
            }
        } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
    }


//    private void save() {
//        final BufferedWriter writer;
//        try {
//            writer = new BufferedWriter(new FileWriter(csvFile));
//            writer.write(HEADER);
//            writer.newLine();
//
//            for (Player player : accounts.values()) {
//                writer.write(player.getName());
//                writer.newLine();
//            }
//
//            writer.close();
//
//        }
//        catch (IOException ex) {
//            throw new RuntimeException(ex);
//        }
//    }

    @Override
    public void save(Player player) {
//        accounts.put(player.getName(), player);
//        currentUsername = player.getName();
//        this.save();


        String query = "INSERT OR REPLACE INTO Users"
            + "(Username, Points, GamesPlayed, Wins, CurrentStreak, LongestStreak, Dist1, Dist2, Dist3, Dist4, Dist5)"
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int[] distribution = player.getGuessDistribution();

        try (Connection connection = connect();
            PreparedStatement statement = connection.prepareStatement(query)){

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

        } catch (SQLException ex){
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
             PreparedStatement statement = connection.prepareStatement(query)){

            statement.setString(1, identifier);

            try (ResultSet resultSet = statement.executeQuery()){
                return resultSet.next();
            }

        } catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }
}
