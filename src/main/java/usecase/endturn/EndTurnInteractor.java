package usecase.endturn;

import entity.Game;
import entity.GameResult;

public class EndTurnInteractor implements EndTurnInputBoundary {

    private final EndTurnOutputBoundary presenter;

    public EndTurnInteractor(EndTurnOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void endTurn(Game game) {
        if (game == null) {
            presenter.presentEndTurnFailure("No active game to end turn for.");
            return;
        }
        try {
            if (game.isGameOver()) {
                presenter.presentGameEnded(game.finish());
                return;
            }
            game.endTurn();
            GameResult standing = game.finish();
            presenter.presentTurnEnded(game.getCurrentPlayer(), standing);
        } catch (Exception e) {
            String message = e.getMessage();
            presenter.presentEndTurnFailure(message != null ? message : "Could not end turn.");
        }
    }
}