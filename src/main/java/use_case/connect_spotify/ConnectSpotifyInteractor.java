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
            SpotifyConnection connection = connectionDAO.get(userId);

            // Reuse an existing valid connection.
            if (connection != null && !connection.isExpired()) {
                presenter.prepareSuccessView(
                        connection.getDisplayName());
                return;
            }

            // Refresh an expired connection when possible.
            if (connection != null
                    && connection.getRefreshToken() != null) {

                connection = spotifyOAuthService.refresh(connection);

            } else {
                // No saved connection: start Spotify OAuth.
                connection = spotifyOAuthService.connect();
            }

            connectionDAO.save(userId, connection);

            presenter.prepareSuccessView(
                    connection.getDisplayName());

        } catch (Exception ex) {
            presenter.prepareFailView(ex.getMessage());
        }
    }
}