package usecases.storage_interfaces;

import entities.ChessGame;
import java.util.List;
import java.util.ArrayList;

/**
 * Saves a user's games so they can be loaded again after the app is closed.
 */
public interface IGameDataAccess {
    /**
     * Checks whether games have been saved for a user.
     *
     * @param username the Chess.com username
     * @return true if saved games exist for this user
     */
    boolean hasGames(String username);

    /**
     * Loads a user's saved games.
     *
     * @param username the Chess.com username
     * @return the saved games, or an empty list if none could be read
     */
    ArrayList<ChessGame> loadGames(String username);

    /**
     * Saves a user's games, replacing any games saved before.
     *
     * @param username the Chess.com username
     * @param games    the games to save
     */
    void saveGames(String username, List<ChessGame> games);

    /**
     * Returns the last user that was loaded successfully.
     *
     * @return the username, or an empty string if no user has been loaded yet
     */
    String getLastUsername();

    /**
     * Remembers the last user that was loaded successfully.
     *
     * @param username the Chess.com username
     */
    void saveLastUsername(String username);
}
