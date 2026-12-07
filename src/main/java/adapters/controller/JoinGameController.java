package adapters.controller;

import usecase.joingame.JoinGameInputBoundary;

import java.util.Objects;

public class JoinGameController {
    private final JoinGameInputBoundary input;

    public JoinGameController(JoinGameInputBoundary input) {
        this.input = Objects.requireNonNull(input, "Join Game input boundary is required.");
    }

    public void onJoinClicked(String nickname, String roomCode) {
        input.joinGame(nickname, roomCode);
    }
}