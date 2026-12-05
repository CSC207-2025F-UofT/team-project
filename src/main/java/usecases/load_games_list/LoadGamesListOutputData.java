package usecases.load_games_list;

import entities.ChessGame;

import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object holding the result of the "Loaded Game List" use case
 */
public class LoadGamesListOutputData {
    private final List<ChessGame> gamesList;
    private final String user;
    private final boolean success;

    /**
     * Constructs an output data with the games, username, and success states
     * @param gamesList the list of games retrieved for the given month
     * @param user the username of the player
     * @param success check if the game is found
     */
    LoadGamesListOutputData(List<ChessGame> gamesList, String user, boolean success) {
        this.gamesList = gamesList;
        this.success = success;
        this.user = user;
    }

    /**
     * returns the list of the game retrieved for requested month
     * @return the list of the game
     */
    public List<ChessGame> getGamesList() {
        return gamesList;
    }

    /**
     * returns whether the operation succeeded
     * @return true if operations succeeded, false if not
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * returns the username associated with the request
     * @return the username
     */
    public String getUser() {
        return user;
    }
}
