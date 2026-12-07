package usecase.loadgame;

import entity.SavedGameResult;
import usecase.savegame.SaveGameDataAccess;

public class LoadGameInteractor implements LoadGameInputBoundary {
    private final SaveGameDataAccess dataAccess;
    private final LoadGameOutputBoundary presenter;

    public LoadGameInteractor(SaveGameDataAccess dataAccess,
                              LoadGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadResult(String slotName) {
        if (slotName == null || slotName.isBlank()) {
            presenter.presentLoadFailure(slotName, "Load name cannot be empty.");
            return;
        }
        String slot = slotName.trim();
        try {
            SavedGameResult saved = dataAccess.load(slot);
            if (saved == null) {
                presenter.presentLoadFailure(slot, "No saved result found for this name.");
                return;
            }
            presenter.presentResultLoaded(saved);
        } catch (Exception e) {
            String message = e.getMessage();
            presenter.presentLoadFailure(slot, message != null ? message : "Could not load game.");
        }
    }
}