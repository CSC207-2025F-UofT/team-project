package interface_adapter.disconnect_spotify;

import interface_adapter.logged_in.LoggedInViewModel;
import use_case.disconnect_spotify.DisconnectSpotifyOutputBoundary;

import javax.swing.SwingUtilities;

public class DisconnectSpotifyPresenter
        implements DisconnectSpotifyOutputBoundary {

    private final LoggedInViewModel viewModel;

    public DisconnectSpotifyPresenter(LoggedInViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {

        SwingUtilities.invokeLater(() -> {
            viewModel.getState().setSpotifyConnected(false);
            viewModel.getState().setSpotifyDisplayName("");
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