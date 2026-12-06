package home.interface_adapter.start_game;

import home.use_case.start_game.StartGameInputBoundary;

public class StartGameController {
    private final StartGameInputBoundary interactor;

    public StartGameController(StartGameInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void startGame() {
        interactor.execute();
    }
}
