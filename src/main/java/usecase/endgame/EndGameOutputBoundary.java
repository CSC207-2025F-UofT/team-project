package usecase.endgame;

import entity.GameResult;

public interface EndGameOutputBoundary {
    void presentGameEnded(GameResult result);
    void presentEndFailure(String reason);
}