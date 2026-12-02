package adapters.controller;

import entity.Game;
import usecase.endturn.EndTurnInputBoundary;

public class EndTurnController {
    private final EndTurnInputBoundary input;

    public EndTurnController(EndTurnInputBoundary input) {
        this.input = input;
    }

    public void onEndTurnClicked(Game game) {
        input.endTurn(game);
    }
}