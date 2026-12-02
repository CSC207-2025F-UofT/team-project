package usecase.endgame;

import entity.Game;
import entity.GameResult;

public class EndGameInteractor implements EndGameInputBoundary {

    private final EndGameOutputBoundary presenter;

    public EndGameInteractor(EndGameOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void endGame(Game game) {
        if (game == null) {
            presenter.presentEndFailure("No active game to end.");
            return;
        }
        try {
            GameResult result = game.finish();
            presenter.presentGameEnded(result);
        } catch (Exception e) {
            presenter.presentEndFailure(e.getMessage());
        }
    }
}