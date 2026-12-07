package usecases.load_games_list;

import entities.ChessGame;

import java.util.List;

/**
 * Output Boundary for the "Load Game List" use case
 */
public interface LoadGamesListOutputBoundary {
    /**
     * Receives the result of the "Load Game List" use case
     * @param outputData the output data containing the loaded games
     */
    void setGamesList(LoadGamesListOutputData outputData);
}
