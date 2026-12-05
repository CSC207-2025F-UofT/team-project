package usecases.load_games_list;

/**
 * Input Boundary for the "Load Game List" use case
 */
public interface LoadGamesListInputBoundary {
    /**
     * Execute the "Load Game List" use case for the specific month
     * @param month the month the game is loaded
     */
    void execute(String month);
}
