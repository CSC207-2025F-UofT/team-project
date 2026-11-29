package adapters.controller;

import usecase.hostgame.HostGameInputBoundary;

public class HostGameController {
    private final HostGameInputBoundary input;

    public HostGameController(HostGameInputBoundary input) {
        this.input = input;
    }

    public void onHostClicked(String nickname) {
        input.hostGame(nickname);
    }

    public void onCancelHostingClicked() {
        input.cancelHosting();
    }
}