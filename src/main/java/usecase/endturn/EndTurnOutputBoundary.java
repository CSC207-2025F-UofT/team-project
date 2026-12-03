package usecase.endturn;

import entity.GameResult;
import entity.Player;

public interface EndTurnOutputBoundary {
    void presentTurnEnded(Player nextPlayer, GameResult standing);
    void presentEndTurnFailure(String message);
    void presentGameEnded(GameResult result);
}