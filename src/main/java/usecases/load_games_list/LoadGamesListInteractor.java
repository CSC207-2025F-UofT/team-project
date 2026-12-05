package usecases.load_games_list;

import entities.ChessGame;
import usecases.storage_interfaces.IGameArchiveStorage;
import usecases.storage_interfaces.IUserStorage;

import java.util.List;

/**
 * Interactor implementation for the "Load Game List" use case
 */
public class LoadGamesListInteractor implements LoadGamesListInputBoundary {
    private final IGameArchiveStorage storage;
    private final IUserStorage userStorage;
    private final LoadGamesListOutputBoundary presenter;

    /**
     * Constructs an interactor for Load Game List with dependencies storage, userStorage and presenter
     * @param storage the storage used to retrieve the game for a given period of time
     * @param userStorage the user storage used to obtain the usernames
     * @param presenter the output boundary that receives the resulting list of the game
     */
    public LoadGamesListInteractor(IGameArchiveStorage storage,
                                   IUserStorage userStorage,
                                   LoadGamesListOutputBoundary presenter) {
        this.storage = storage;
        this.presenter = presenter;
        this.userStorage = userStorage;
    }

    /**
     * Executes "Load Game List" use case for the given month
     * @param month the month the game is loaded
     */
    @Override
    public void execute(String month) {
        List<ChessGame> games = storage.getGames(month);
        if (games.isEmpty()) {
            presenter.setGamesList(new LoadGamesListOutputData(games, "", false));
            return;
        }
        storage.setMonth(month);
        presenter.setGamesList(new LoadGamesListOutputData(games, userStorage.getUsername(), true));
    }
}
