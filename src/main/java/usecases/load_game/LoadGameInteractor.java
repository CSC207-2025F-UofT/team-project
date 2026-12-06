package usecases.load_game;

import entities.ChessGame;
import java.util.List;
import usecases.load_player_cards.LoadPlayerCardsInputBoundary;
import usecases.load_player_cards.LoadPlayerCardsInputData;
import usecases.navigate_game.NavigateGameInputBoundary;
import usecases.storage_interfaces.IActiveGameStorage;
import usecases.storage_interfaces.IGameArchiveStorage;

public class LoadGameInteractor implements LoadGameInputBoundary {
    private final NavigateGameInputBoundary navigateGameInteractor;
    private final LoadPlayerCardsInputBoundary loadPlayerCardsInteractor;
    private final IGameArchiveStorage gameArchiveStorage;
    private final IActiveGameStorage activeGameStorage;

    /**
     * Creates the interactor.
     *
     * @param navigateGameInteractor    shows the game's starting position
     * @param loadPlayerCardsInteractor loads both players' cards
     * @param gameArchiveStorage        holds the selected month's games
     * @param activeGameStorage         where the opened game is stored
     */
    public LoadGameInteractor(NavigateGameInputBoundary navigateGameInteractor,
                              LoadPlayerCardsInputBoundary loadPlayerCardsInteractor,
                              IGameArchiveStorage gameArchiveStorage,
                              IActiveGameStorage activeGameStorage) {
        this.navigateGameInteractor = navigateGameInteractor;
        this.loadPlayerCardsInteractor = loadPlayerCardsInteractor;
        this.gameArchiveStorage = gameArchiveStorage;
        this.activeGameStorage = activeGameStorage;
    }

    /**
     * Opens the game at position gameNum in the selected month's list,
     * shows its starting position and loads both players' cards.
     * An index outside the list is ignored, so the current game stays open.
     *
     * @param gameNum index of the game in the selected month's list (0 is the first game)
     */
    @Override
    public void execute(int gameNum) {
        List<ChessGame> games = gameArchiveStorage.getGames(gameArchiveStorage.getMonth());
        if (gameNum < 0 || gameNum >= games.size()) {
            return;
        }
        ChessGame game = games.get(gameNum);
        activeGameStorage.setActiveGame(game);
        navigateGameInteractor.setMove(0);
        loadPlayerCardsInteractor.execute(new LoadPlayerCardsInputData(
                game.getWhiteUser(),
                game.getBlackUser(),
                game.getWhiteRating(),
                game.getBlackRating()));
    }
}