package use_case.connect_spotify;

public interface ConnectSpotifyOutputBoundary {

    void prepareSuccessView(String displayName);

    void prepareFailView(String error);
}