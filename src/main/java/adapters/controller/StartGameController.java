package adapters.controller;

import usecase.startgame.StartGameInputBoundary;

import java.util.Objects;

public class StartGameController {
    private final StartGameInputBoundary input;

    public StartGameController(StartGameInputBoundary input) {
        this.input = Objects.requireNonNull(input, "Start Game input boundary is required.");
    }
    public void onStartMatchClicked(String player1Name, String player2Name) {
        input.startGame(player1Name, player2Name);
    }
}