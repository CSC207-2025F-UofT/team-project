package usecase.loadgame;

import entity.SavedGameResult;

public interface LoadGameOutputBoundary {
    void presentResultLoaded(SavedGameResult saved);
    void presentLoadFailure(String slotName, String reason);
}