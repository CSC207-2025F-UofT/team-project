package interface_adapter.connect_spotify;

import interface_adapter.logged_in.LoggedInViewModel;
import use_case.connect_spotify.ConnectSpotifyOutputBoundary;

import javax.swing.SwingUtilities;

public class ConnectSpotifyPresenter
        implements ConnectSpotifyOutputBoundary {

    private final LoggedInViewModel viewModel;

    public ConnectSpotifyPresenter(LoggedInViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String displayName) {

        SwingUtilities.invokeLater(() -> {
            viewModel.getState().setSpotifyConnected(true);
            viewModel.getState().setSpotifyDisplayName(displayName);
            viewModel.getState().setSpotifyError(null);
            viewModel.notifyStateChanged();
        });
    }

    @Override
    public void prepareFailView(String error) {

        SwingUtilities.invokeLater(() -> {
            viewModel.getState().setSpotifyError(error);
            viewModel.notifyStateChanged();
        });
    }
}