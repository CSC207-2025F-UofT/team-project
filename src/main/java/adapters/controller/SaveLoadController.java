package adapters.controller;

import entity.Game;
import usecase.loadgame.LoadGameInputBoundary;
import usecase.savegame.SaveGameInputBoundary;

import java.util.Objects;

public class SaveLoadController {
    private final SaveGameInputBoundary saveInput;
    private final LoadGameInputBoundary loadInput;
    private Game currentGame;

    public SaveLoadController(SaveGameInputBoundary saveInput,
                              LoadGameInputBoundary loadInput) {
        this.saveInput = Objects.requireNonNull(saveInput, "Save Game input boundary is required.");
        this.loadInput = Objects.requireNonNull(loadInput, "Load Game input boundary is required.");
    }

    public void setCurrentGame(Game game) { this.currentGame = game; }

    public void onSaveResultClicked(String slotName) {
        saveInput.saveGame(currentGame, slotName);
    }

    public void onLoadResultClicked(String slotName) {
        loadInput.loadResult(slotName);
    }
}