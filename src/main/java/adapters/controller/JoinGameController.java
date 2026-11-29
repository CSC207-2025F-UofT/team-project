package adapters.controller;

import usecase.joingame.JoinGameInputBoundary;

public class JoinGameController {
    private final JoinGameInputBoundary input;

    public JoinGameController(JoinGameInputBoundary input) {
        this.input = input;
    }

    public void onJoinClicked(String nickname, String roomCode) {
        input.joinGame(nickname, roomCode);
    }
}