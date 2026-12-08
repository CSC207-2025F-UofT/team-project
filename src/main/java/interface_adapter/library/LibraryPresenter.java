package interface_adapter.library;

import entity.Song;
import interface_adapter.song_collection.SongCollectionState;
import interface_adapter.song_collection.SongCollectionViewModel;
import interface_adapter.song_collection.SongRow;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import use_case.library.LibraryOutputBoundary;
import use_case.library.LibraryOutputData;
import use_case.library.PlaylistSummary;
import use_case.library.PlaylistTracksOutputData;

/**
 * Presenter for the Library use case. Updates the Library sidebar ViewModel
 * and pushes opened playlist tracks into the shared SongCollectionViewModel.
 */
public class LibraryPresenter implements LibraryOutputBoundary {

    private static final String UNKNOWN_ARTIST = "Unknown artist";

    private final LibraryViewModel libraryViewModel;
    private final SongCollectionViewModel songCollectionViewModel;

    /**
     * Creates the Library presenter.
     *
     * @param libraryViewModel        the sidebar view model
     * @param songCollectionViewModel the shared song table view model
     */
    public LibraryPresenter(LibraryViewModel libraryViewModel,
                            SongCollectionViewModel songCollectionViewModel) {
        this.libraryViewModel = libraryViewModel;
        this.songCollectionViewModel = songCollectionViewModel;
    }

    @Override
    public void presentLibrary(final LibraryOutputData outputData) {
        final List<PlaylistItem> items = new ArrayList<>();
        for (PlaylistSummary summary : outputData.getPlaylists()) {
            items.add(new PlaylistItem(
                    summary.getId(),
                    summary.getName(),
                    summary.getTrackCount(),
                    summary.isEditable()));
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final LibraryState state = libraryViewModel.getState();
                state.setPlaylists(items);
                state.setStatusMessage(outputData.getStatusMessage());
                state.setErrorMessage("");
                libraryViewModel.notifyStateChanged();
            }
        });
    }

    @Override
    public void presentPlaylistTracks(final PlaylistTracksOutputData outputData) {
        final List<SongRow> rows = new ArrayList<>();
        for (Song song : outputData.getSongs()) {
            final String artists = song.getArtists().isEmpty()
                    ? UNKNOWN_ARTIST
                    : String.join(", ", song.getArtists());
            final String year = song.getReleaseYear() > 0
                    ? String.valueOf(song.getReleaseYear())
                    : "";
            rows.add(new SongRow(song.getTitle(), artists, song.getAlbum(), year));
        }

        final String message;
        if (outputData.getPlaylistName().isEmpty()) {
            message = "";
        } else if (rows.isEmpty()) {
            message = outputData.getPlaylistName() + " (0 songs)";
        } else {
            message = outputData.getPlaylistName() + " (" + rows.size()
                    + (rows.size() == 1 ? " song)" : " songs)");
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final LibraryState libState = libraryViewModel.getState();
                libState.setActivePlaylistId(outputData.getPlaylistId());
                libState.setErrorMessage("");
                libraryViewModel.notifyStateChanged();

                final SongCollectionState collectionState = songCollectionViewModel.getState();
                collectionState.setSongs(rows);
                collectionState.setSourceSongs(outputData.getSongs());
                collectionState.setActivePlaylistId(outputData.getPlaylistId());
                collectionState.setActivePlaylistEditable(outputData.isEditable());
                collectionState.setMessage(message);
                songCollectionViewModel.notifyStateChanged();
            }
        });
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                final LibraryState state = libraryViewModel.getState();
                state.setErrorMessage(errorMessage);
                state.setStatusMessage("");
                libraryViewModel.notifyStateChanged();
            }
        });
    }
}