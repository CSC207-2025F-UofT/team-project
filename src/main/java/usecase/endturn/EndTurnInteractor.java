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
            game.endTurn();
            GameResult standing = game.finish();
            presenter.presentTurnEnded(game.getCurrentPlayer(), standing);   // ← 调用点在这
        } catch (Exception e) {
            presenter.presentEndTurnFailure(e.getMessage());
        }
    }
}