package use_case.library;

import entity.Playlist;
import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import use_case.common.CurrentUserDataAccessInterface;
import use_case.generate_playlist.LikedSongsDataAccessInterface;
import java.util.HashSet;
import java.util.Set;


/**
 * Interactor for the Library use case. Manages viewing Liked Songs and saved playlists,
 * creating and deleting playlists, and adding or removing songs.
 */
public class LibraryInteractor implements LibraryInputBoundary {

    private static final String LIKED_SONGS_NAME = "Liked Songs";
    private static final String NOT_LOGGED_IN_ERROR = "No user is currently logged in.";

    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final LibraryPlaylistDataAccessInterface playlistDataAccess;
    private final LikedSongsDataAccessInterface likedSongsDataAccess;
    private final LibraryOutputBoundary presenter;

    /**
     * Constructs a LibraryInteractor with its narrow data access dependencies.
     *
     * @param currentUserDataAccess provides the active user ID
     * @param playlistDataAccess    reads and persists user playlists
     * @param likedSongsDataAccess  reads the user's imported liked songs
     * @param presenter             receives library updates and errors
     */
    public LibraryInteractor(CurrentUserDataAccessInterface currentUserDataAccess,
                             LibraryPlaylistDataAccessInterface playlistDataAccess,
                             LikedSongsDataAccessInterface likedSongsDataAccess,
                             LibraryOutputBoundary presenter) {
        this.currentUserDataAccess = currentUserDataAccess;
        this.playlistDataAccess = playlistDataAccess;
        this.likedSongsDataAccess = likedSongsDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadLibrary() {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        presenter.presentLibrary(buildLibraryOutput(userId, ""));
    }

    @Override
    public void openPlaylist(String playlistId) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (playlistId == null || playlistId.trim().isEmpty()) {
            presenter.prepareFailView("Select a playlist to view.");
            return;
        }

        if (LIKED_SONGS_ID.equals(playlistId)) {
            final List<Song> liked = getLikedSongsSafe(userId);
            presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                    LIKED_SONGS_ID, LIKED_SONGS_NAME, liked, false));
            return;
        }

        final Playlist playlist = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (playlist == null) {
            presenter.prepareFailView("That playlist could not be found.");
            return;
        }

        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                playlist.getId(), playlist.getName(), playlist.getSongs(), true));
    }

    @Override
    public void createPlaylist(String playlistName) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }

        final String trimmed = playlistName == null ? "" : playlistName.trim();
        if (trimmed.isEmpty()) {
            presenter.prepareFailView("Playlist name cannot be empty.");
            return;
        }
        if (LIKED_SONGS_NAME.equalsIgnoreCase(trimmed)) {
            presenter.prepareFailView("\"Liked Songs\" is a reserved playlist name.");
            return;
        }

        for (Playlist existing : getPlaylistsSafe(userId)) {
            if (existing.getName().equalsIgnoreCase(trimmed)) {
                presenter.prepareFailView(
                        "A playlist named \"" + trimmed + "\" already exists.");
                return;
            }
        }

        final Playlist created = new Playlist(
                UUID.randomUUID().toString(), trimmed, Collections.<Song>emptyList());
        playlistDataAccess.savePlaylist(userId, created);

        presenter.presentLibrary(buildLibraryOutput(
                userId, "Created playlist \"" + trimmed + "\"."));
        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                created.getId(), created.getName(), created.getSongs(), true));
    }

    @Override
    public void addSongToPlaylist(String playlistId, Song song) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (song == null) {
            presenter.prepareFailView("Select a song to add first.");
            return;
        }
        if (LIKED_SONGS_ID.equals(playlistId)) {
            presenter.prepareFailView("Songs cannot be added directly to Liked Songs.");
            return;
        }

        final Playlist playlist = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (playlist == null) {
            presenter.prepareFailView("Choose a valid playlist to add the song to.");
            return;
        }

        for (Song existing : playlist.getSongs()) {
            if (existing.getSpotifyId().equals(song.getSpotifyId())) {
                presenter.prepareFailView("\"" + song.getTitle() + "\" is already in \""
                        + playlist.getName() + "\".");
                return;
            }
        }

        final List<Song> updatedSongs = new ArrayList<>(playlist.getSongs());
        updatedSongs.add(song);
        final Playlist updated = new Playlist(playlist.getId(), playlist.getName(), updatedSongs);
        playlistDataAccess.savePlaylist(userId, updated);

        presenter.presentLibrary(buildLibraryOutput(
                userId, "Added \"" + song.getTitle() + "\" to \"" + playlist.getName() + "\"."));
    }

    @Override
    public void removeSongFromPlaylist(String playlistId, String spotifyId) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (LIKED_SONGS_ID.equals(playlistId)) {
            presenter.prepareFailView("Songs cannot be removed from Liked Songs here.");
            return;
        }
        if (spotifyId == null || spotifyId.trim().isEmpty()) {
            presenter.prepareFailView("Select a song to remove first.");
            return;
        }

        final Playlist playlist = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (playlist == null) {
            presenter.prepareFailView("That playlist could not be found.");
            return;
        }

        final List<Song> updatedSongs = new ArrayList<>();
        String removedTitle = null;
        for (Song song : playlist.getSongs()) {
            if (removedTitle == null && song.getSpotifyId().equals(spotifyId)) {
                removedTitle = song.getTitle();
            } else {
                updatedSongs.add(song);
            }
        }

        if (removedTitle == null) {
            presenter.prepareFailView("That song is not in \"" + playlist.getName() + "\".");
            return;
        }

        final Playlist updated = new Playlist(playlist.getId(), playlist.getName(), updatedSongs);
        playlistDataAccess.savePlaylist(userId, updated);

        presenter.presentLibrary(buildLibraryOutput(
                userId, "Removed \"" + removedTitle + "\" from \"" + playlist.getName() + "\"."));
        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                updated.getId(), updated.getName(), updated.getSongs(), true));
    }

    @Override
    public void deletePlaylist(String playlistId) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (LIKED_SONGS_ID.equals(playlistId)) {
            presenter.prepareFailView("Liked Songs cannot be deleted.");
            return;
        }

        final Playlist existing = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (existing == null || !playlistDataAccess.deletePlaylist(userId, playlistId)) {
            presenter.prepareFailView("That playlist could not be found.");
            return;
        }

        presenter.presentLibrary(buildLibraryOutput(
                userId, "Deleted playlist \"" + existing.getName() + "\"."));
        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                "", "", Collections.<Song>emptyList(), false));
    }

    @Override
    public void createPlaylistWithSongs(String playlistName, List<Song> songs) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }

        final String trimmed = playlistName == null ? "" : playlistName.trim();
        if (trimmed.isEmpty()) {
            presenter.prepareFailView("Playlist name cannot be empty.");
            return;
        }
        if (LIKED_SONGS_NAME.equalsIgnoreCase(trimmed)) {
            presenter.prepareFailView("\"Liked Songs\" is a reserved playlist name.");
            return;
        }
        for (Playlist existing : getPlaylistsSafe(userId)) {
            if (existing.getName().equalsIgnoreCase(trimmed)) {
                presenter.prepareFailView(
                        "A playlist named \"" + trimmed + "\" already exists.");
                return;
            }
        }

        final List<Song> uniqueSongs = new ArrayList<>();
        final Set<String> seenIds = new HashSet<>();
        if (songs != null) {
            for (Song song : songs) {
                if (song != null && seenIds.add(song.getSpotifyId())) {
                    uniqueSongs.add(song);
                }
            }
        }

        final Playlist created = new Playlist(
                UUID.randomUUID().toString(), trimmed, uniqueSongs);
        playlistDataAccess.savePlaylist(userId, created);

        presenter.presentLibrary(buildLibraryOutput(
                userId,
                "Created \"" + trimmed + "\" with " + uniqueSongs.size()
                        + (uniqueSongs.size() == 1 ? " song." : " songs.")));
        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                created.getId(), created.getName(), created.getSongs(), true));
    }

    @Override
    public void addSongsToPlaylist(String playlistId, List<Song> songs) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (songs == null || songs.isEmpty()) {
            presenter.prepareFailView("Select at least one song to add.");
            return;
        }
        if (LIKED_SONGS_ID.equals(playlistId)) {
            presenter.prepareFailView("Songs cannot be added directly to Liked Songs.");
            return;
        }

        final Playlist playlist = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (playlist == null) {
            presenter.prepareFailView("Choose a valid playlist to add songs to.");
            return;
        }

        final Set<String> existingIds = new HashSet<>();
        for (Song existing : playlist.getSongs()) {
            existingIds.add(existing.getSpotifyId());
        }

        final List<Song> updatedSongs = new ArrayList<>(playlist.getSongs());
        int addedCount = 0;
        for (Song song : songs) {
            if (song != null && existingIds.add(song.getSpotifyId())) {
                updatedSongs.add(song);
                addedCount++;
            }
        }

        if (addedCount == 0) {
            presenter.prepareFailView("Selected songs are already in \""
                    + playlist.getName() + "\".");
            return;
        }

        final Playlist updated = new Playlist(playlist.getId(), playlist.getName(), updatedSongs);
        playlistDataAccess.savePlaylist(userId, updated);

        final int skipped = songs.size() - addedCount;
        final String suffix = skipped > 0 ? " (" + skipped + " already present)." : ".";
        presenter.presentLibrary(buildLibraryOutput(
                userId,
                "Added " + addedCount + (addedCount == 1 ? " song" : " songs")
                        + " to \"" + playlist.getName() + "\"" + suffix));
    }

    @Override
    public void removeSongsFromPlaylist(String playlistId, List<String> spotifyIds) {
        final String userId = currentUserDataAccess.getCurrentUserId();
        if (userId == null) {
            presenter.prepareFailView(NOT_LOGGED_IN_ERROR);
            return;
        }
        if (LIKED_SONGS_ID.equals(playlistId)) {
            presenter.prepareFailView("Songs cannot be removed from Liked Songs here.");
            return;
        }
        if (spotifyIds == null || spotifyIds.isEmpty()) {
            presenter.prepareFailView("Select at least one song to remove.");
            return;
        }

        final Playlist playlist = playlistDataAccess.getPlaylistById(userId, playlistId);
        if (playlist == null) {
            presenter.prepareFailView("Open a saved playlist before removing songs.");
            return;
        }

        final Set<String> toRemove = new HashSet<>(spotifyIds);
        final List<Song> remaining = new ArrayList<>();
        int removedCount = 0;
        for (Song song : playlist.getSongs()) {
            if (toRemove.contains(song.getSpotifyId())) {
                removedCount++;
            } else {
                remaining.add(song);
            }
        }

        if (removedCount == 0) {
            presenter.prepareFailView("None of the selected songs are in \""
                    + playlist.getName() + "\".");
            return;
        }

        final Playlist updated = new Playlist(playlist.getId(), playlist.getName(), remaining);
        playlistDataAccess.savePlaylist(userId, updated);

        presenter.presentLibrary(buildLibraryOutput(
                userId,
                "Removed " + removedCount + (removedCount == 1 ? " song" : " songs")
                        + " from \"" + playlist.getName() + "\"."));
        presenter.presentPlaylistTracks(new PlaylistTracksOutputData(
                updated.getId(), updated.getName(), updated.getSongs(), true));
    }

    private LibraryOutputData buildLibraryOutput(String userId, String statusMessage) {
        final List<PlaylistSummary> summaries = new ArrayList<>();
        final List<Song> likedSongs = getLikedSongsSafe(userId);
        summaries.add(new PlaylistSummary(
                LIKED_SONGS_ID, LIKED_SONGS_NAME, likedSongs.size(), false));

        for (Playlist playlist : getPlaylistsSafe(userId)) {
            summaries.add(new PlaylistSummary(
                    playlist.getId(),
                    playlist.getName(),
                    playlist.getSongs().size(),
                    true));
        }
        return new LibraryOutputData(summaries, statusMessage);
    }

    private List<Song> getLikedSongsSafe(String userId) {
        if (likedSongsDataAccess == null) {
            return Collections.emptyList();
        }
        final List<Song> liked = likedSongsDataAccess.getLikedSongs(userId);
        return liked == null ? Collections.<Song>emptyList() : liked;
    }

    private List<Playlist> getPlaylistsSafe(String userId) {
        final List<Playlist> playlists = playlistDataAccess.getPlaylists(userId);
        return playlists == null ? Collections.<Playlist>emptyList() : playlists;
    }
}