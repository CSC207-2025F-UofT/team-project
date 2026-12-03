package adapters.controller;

import usecase.hostgame.HostGameInputBoundary;

import java.util.Objects;

public class HostGameController {
    private final HostGameInputBoundary input;

    public HostGameController(HostGameInputBoundary input) {
        this.input = Objects.requireNonNull(input, "Host Game input boundary is required.");
    }

    public void onHostClicked(String nickname) {
        input.hostGame(nickname);
    }

    public void onCancelHostingClicked() {
        input.cancelHosting();
    }
}