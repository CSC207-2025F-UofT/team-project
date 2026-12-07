package usecase.startgame;

import entity.Game;
import entity.Player;

import java.util.ArrayList;
import java.util.List;

public class StartGameInteractor implements StartGameInputBoundary {
    private static final int INITIAL_HAND_SIZE = 5;

    private final StartGameOutputBoundary presenter;

    public StartGameInteractor(StartGameOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void startGame(String player1Name, String player2Name) {
        try {
            presenter.presentGameStarted(createMatch(player1Name, player2Name));
        } catch (IllegalArgumentException failure) {
            presenter.presentStartFailure(failure.getMessage());
        }
    }

    public static Game createMatch(String player1Name, String player2Name) {
        String first = player1Name == null ? "" : player1Name.trim();
        String second = player2Name == null ? "" : player2Name.trim();
        if (first.isEmpty() || second.isEmpty()) throw new IllegalArgumentException("Both player names are required.");
        if (first.equals(second)) throw new IllegalArgumentException("Player names must be different.");
        var game = new Game(new ArrayList<>(List.of(new Player(first), new Player(second))));
        game.dealInitialHands(INITIAL_HAND_SIZE);
        return game;
    }
}
