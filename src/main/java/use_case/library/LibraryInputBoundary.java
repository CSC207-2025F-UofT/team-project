package use_case.library;

import entity.Song;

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
}