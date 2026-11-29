package use_case.connect_spotify;

import data_access.spotify.SpotifyOAuthService;
import entity.SpotifyConnection;
import use_case.common.CurrentUserDataAccessInterface;

public class ConnectSpotifyInteractor
        implements ConnectSpotifyInputBoundary {

    private final CurrentUserDataAccessInterface currentUserDAO;
    private final SpotifyConnectionDataAccessInterface connectionDAO;
    private final SpotifyOAuthService spotifyOAuthService;
    private final ConnectSpotifyOutputBoundary presenter;

    public ConnectSpotifyInteractor(
            CurrentUserDataAccessInterface currentUserDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            SpotifyOAuthService spotifyOAuthService,
            ConnectSpotifyOutputBoundary presenter) {

        this.currentUserDAO = currentUserDAO;
        this.connectionDAO = connectionDAO;
        this.spotifyOAuthService = spotifyOAuthService;
        this.presenter = presenter;
    }

    @Override
    public void execute() {

        String userId = currentUserDAO.getCurrentUserId();

        if (userId == null) {
            presenter.prepareFailView(
                    "No Music Explorer user is currently logged in.");
            return;
        }

        try {
            SpotifyConnection connection =
                    spotifyOAuthService.connect();

            connectionDAO.save(userId, connection);

            presenter.prepareSuccessView(
                    connection.getDisplayName());

        } catch (Exception ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}