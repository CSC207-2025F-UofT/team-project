package usecase.endturn;

import entity.GameResult;
import entity.Player;

public interface EndTurnOutputBoundary {
    /// nextPlayer: whose turn it now is; standing: current score snapshot after the draw.
    void presentTurnEnded(Player nextPlayer, GameResult standing);
    void presentEndTurnFailure(String reason);
}
