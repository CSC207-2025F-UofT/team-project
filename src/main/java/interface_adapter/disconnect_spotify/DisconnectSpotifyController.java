package interface_adapter.disconnect_spotify;

import use_case.disconnect_spotify.DisconnectSpotifyInputBoundary;

public class DisconnectSpotifyController {

    private final DisconnectSpotifyInputBoundary interactor;

    public DisconnectSpotifyController(
            DisconnectSpotifyInputBoundary interactor) {

        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}