package interface_adapter.library;

import entity.Song;
import interface_adapter.song_collection.SongCollectionState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import use_case.library.LibraryInputBoundary;

/**
 * Controller for the Library use case. Resolves selected rows from the shared
 * SongCollectionState so the View stays decoupled from entity.Song.
 */
public class LibraryController {

    private final LibraryInputBoundary interactor;
    private final Supplier<SongCollectionState> songCollectionStateSupplier;

    /**
     * Constructs a LibraryController.
     *
     * @param interactor                  the library use case interactor
     * @param songCollectionStateSupplier supplies the active SongCollectionState
     */
    public LibraryController(LibraryInputBoundary interactor,
                             Supplier<SongCollectionState> songCollectionStateSupplier) {
        this.interactor = interactor;
        this.songCollectionStateSupplier = songCollectionStateSupplier;
    }

    public void loadLibrary() {
        interactor.loadLibrary();
    }

    public void openPlaylist(String playlistId) {
        interactor.openPlaylist(playlistId);
    }

    public void createPlaylist(String playlistName) {
        interactor.createPlaylist(playlistName);
    }

    public void deletePlaylist(String playlistId) {
        interactor.deletePlaylist(playlistId);
    }

    /**
     * Adds the song at the selected row in SongCollectionView to the target playlist.
     *
     * @param targetPlaylistId the destination playlist ID
     * @param selectedRowIndex the selected row index in SongCollectionView
     */
    public void addSelectedSongToPlaylist(String targetPlaylistId, int selectedRowIndex) {
        final Song selectedSong = resolveSelectedSong(selectedRowIndex);
        interactor.addSongToPlaylist(targetPlaylistId, selectedSong);
    }

    /**
     * Removes the song at the selected row from the currently open playlist.
     *
     * @param selectedRowIndex the selected row index in SongCollectionView
     */
    public void removeSelectedSongFromOpenPlaylist(int selectedRowIndex) {
        final SongCollectionState state = songCollectionStateSupplier == null
                ? null
                : songCollectionStateSupplier.get();
        final String openPlaylistId = state == null ? "" : state.getActivePlaylistId();
        final Song selectedSong = resolveSelectedSong(selectedRowIndex);
        final String spotifyId = selectedSong == null ? "" : selectedSong.getSpotifyId();
        interactor.removeSongFromPlaylist(openPlaylistId, spotifyId);
    }

    private Song resolveSelectedSong(int selectedRowIndex) {
        if (selectedRowIndex < 0 || songCollectionStateSupplier == null) {
            return null;
        }
        final SongCollectionState state = songCollectionStateSupplier.get();
        if (state == null) {
            return null;
        }
        final List<Song> songs = state.getSourceSongs();
        if (selectedRowIndex >= songs.size()) {
            return null;
        }
        return songs.get(selectedRowIndex);
    }

    public void createPlaylistFromSelectedSongs(String playlistName, int[] selectedModelRows) {
        interactor.createPlaylistWithSongs(playlistName, resolveSelectedSongs(selectedModelRows));
    }

    public void addSelectedSongsToPlaylist(String targetPlaylistId, int[] selectedModelRows) {
        interactor.addSongsToPlaylist(targetPlaylistId, resolveSelectedSongs(selectedModelRows));
    }

    public void removeSelectedSongsFromOpenPlaylist(int[] selectedModelRows) {
        final SongCollectionState state = songCollectionStateSupplier == null
                ? null
                : songCollectionStateSupplier.get();
        final String openPlaylistId = state == null ? "" : state.getActivePlaylistId();
        final List<String> ids = new ArrayList<>();
        for (Song song : resolveSelectedSongs(selectedModelRows)) {
            ids.add(song.getSpotifyId());
        }
        interactor.removeSongsFromPlaylist(openPlaylistId, ids);
    }

    private List<Song> resolveSelectedSongs(int[] selectedModelRows) {
        final List<Song> selected = new ArrayList<>();
        if (selectedModelRows == null || selectedModelRows.length == 0
                || songCollectionStateSupplier == null) {
            return selected;
        }
        final SongCollectionState state = songCollectionStateSupplier.get();
        if (state == null) {
            return selected;
        }
        final List<Song> songs = state.getSourceSongs();
        for (int rowIndex : selectedModelRows) {
            if (rowIndex >= 0 && rowIndex < songs.size()) {
                selected.add(songs.get(rowIndex));
            }
        }
        return selected;
    }
}