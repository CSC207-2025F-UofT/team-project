
package interface_adapter.import_spotify_collection;

import interface_adapter.view_spotify_library.SpotifyLibraryViewModel;

import javax.swing.SwingUtilities;

import use_case.import_spotify_collection.ImportSpotifyCollectionOutputBoundary;
import use_case.import_spotify_collection.ImportSpotifyCollectionOutputData;

/**
 * Reports collection import outcomes in the Spotify library window.
 */
public class ImportSpotifyCollectionPresenter
        implements ImportSpotifyCollectionOutputBoundary {

    private final SpotifyLibraryViewModel viewModel;

    public ImportSpotifyCollectionPresenter(
            SpotifyLibraryViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            ImportSpotifyCollectionOutputData data) {

        SwingUtilities.invokeLater(() -> {

            viewModel.setMessage(
                    "Imported "
                            + data.getPlaylist().getName()
                            + " ("
                            + data.getPlaylist().size()
                            + " tracks).");

            viewModel.setBusy(false);
        });
    }

    @Override
    public void prepareFailView(String message) {

        SwingUtilities.invokeLater(() -> {

            viewModel.setMessage(message);

            viewModel.setBusy(false);
        });
    }
}
