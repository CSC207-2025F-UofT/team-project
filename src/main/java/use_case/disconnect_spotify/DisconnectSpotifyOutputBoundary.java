package use_case.disconnect_spotify;

public interface DisconnectSpotifyOutputBoundary {

    void prepareSuccessView();

    void prepareFailView(String error);
}