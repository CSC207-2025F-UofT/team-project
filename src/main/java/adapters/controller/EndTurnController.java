package adapters.controller;

import entity.Game;
import usecase.endturn.EndTurnInputBoundary;

import java.util.Objects;

public class EndTurnController {
    private final EndTurnInputBoundary input;

    public EndTurnController(EndTurnInputBoundary input) {
        this.input = Objects.requireNonNull(input, "End Turn input boundary is required.");
    }

    public void onEndTurnClicked(Game game) {
        input.endTurn(game);
    }
}