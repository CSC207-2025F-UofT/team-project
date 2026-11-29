package use_case.disconnect_spotify;

import use_case.common.CurrentUserDataAccessInterface;
import use_case.connect_spotify.SpotifyConnectionDataAccessInterface;

public class DisconnectSpotifyInteractor
        implements DisconnectSpotifyInputBoundary {

    private final CurrentUserDataAccessInterface currentUserDAO;
    private final SpotifyConnectionDataAccessInterface connectionDAO;
    private final DisconnectSpotifyOutputBoundary presenter;

    public DisconnectSpotifyInteractor(
            CurrentUserDataAccessInterface currentUserDAO,
            SpotifyConnectionDataAccessInterface connectionDAO,
            DisconnectSpotifyOutputBoundary presenter) {

        this.currentUserDAO = currentUserDAO;
        this.connectionDAO = connectionDAO;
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

        connectionDAO.delete(userId);

        presenter.prepareSuccessView();
    }
}