package use_case.library;

import entity.Song;
import java.util.List;

/**
 * Input boundary for the Library use case.
 */
public interface LibraryInputBoundary {

    String LIKED_SONGS_ID = "__LIKED_SONGS__";

    /**
     * Loads the current user's library (Liked Songs plus saved playlists).
     */
    void loadLibrary();

    /**
     * Opens a playlist (or Liked Songs) so its tracks are displayed.
     *
     * @param playlistId the target playlist ID
     */
    void openPlaylist(String playlistId);

    /**
     * Creates a new empty playlist in the user's library.
     *
     * @param playlistName the desired playlist name
     */
    void createPlaylist(String playlistName);

    /**
     * Adds a song to an existing user playlist.
     *
     * @param playlistId the destination playlist ID
     * @param song       the song to add
     */
    void addSongToPlaylist(String playlistId, Song song);

    /**
     * Removes a song from an existing user playlist.
     *
     * @param playlistId the target playlist ID
     * @param spotifyId  the Spotify ID of the song to remove
     */
    void removeSongFromPlaylist(String playlistId, String spotifyId);

    /**
     * Deletes a user playlist from the library.
     *
     * @param playlistId the target playlist ID
     */
    void deletePlaylist(String playlistId);

    /**
     * Creates a new playlist pre-populated with the given songs.
     *
     * @param playlistName the desired playlist name
     * @param songs        the initial songs to include
     */
    void createPlaylistWithSongs(String playlistName, List<Song> songs);

    /**
     * Adds multiple songs to an existing user playlist, skipping duplicates.
     *
     * @param playlistId the destination playlist ID
     * @param songs      the songs to add
     */
    void addSongsToPlaylist(String playlistId, List<Song> songs);

    /**
     * Removes multiple songs from an existing user playlist.
     *
     * @param playlistId the target playlist ID
     * @param spotifyIds the Spotify IDs of the songs to remove
     */
    void removeSongsFromPlaylist(String playlistId, List<String> spotifyIds);
}