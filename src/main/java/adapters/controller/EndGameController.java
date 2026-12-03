package adapters.controller;

import entity.Game;
import usecase.endgame.EndGameInputBoundary;

import java.util.Objects;

public class EndGameController {
    private final EndGameInputBoundary input;

    public EndGameController(EndGameInputBoundary input) {
        this.input = Objects.requireNonNull(input, "End Game input boundary is required.");
    }

    public void onEndGameClicked(Game game) {
        input.endGame(game);
    }
}