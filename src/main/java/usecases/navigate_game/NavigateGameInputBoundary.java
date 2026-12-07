package usecases.navigate_game;

public interface NavigateGameInputBoundary {
    /**
     * Attempts to advance by one position in the active game.
     */
    void nextMove();
    /**
     * Attempts to go back by one position in the active game.
     */
    void prevMove();
    /**
     * Attempts to select a position in the active game.
     *
     * @param moveNum zero-based position index, with zero denoting the initial board
     */
    void setMove(int moveNum);
}
