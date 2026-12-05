package interface_adapters.board.load_game;

import usecases.load_game.LoadGameInputBoundary;
import usecases.load_player_cards.LoadPlayerCardsInputBoundary;

public class LoadGameController {
    private final LoadGameInputBoundary gameLoadInteractor;

    public LoadGameController(LoadGameInputBoundary gameLoadInteractor) {
        this.gameLoadInteractor = gameLoadInteractor;
    }

    /**
     * Opens the game at the selected index in the list
     * @param gameNum index of the selected game
     */
    public void accept(int gameNum) {
        gameLoadInteractor.execute(gameNum);
    }
}
