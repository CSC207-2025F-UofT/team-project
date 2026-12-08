package use_case.library;

import entity.Playlist;
import java.util.List;

/**
 * Narrow data access interface for managing a user's saved playlists in the Library use case.
 */
public interface LibraryPlaylistDataAccessInterface {

    /**
     * Returns all saved playlists belonging to the given user.
     *
     * @param userId the user identifier
     * @return list of playlists (empty if none exist)
     */
    List<Playlist> getPlaylists(String userId);

    /**
     * Finds a single playlist by ID for the given user.
     *
     * @param userId     the user identifier
     * @param playlistId the playlist identifier
     * @return the matching Playlist, or null if not found
     */
    Playlist getPlaylistById(String userId, String playlistId);

    /**
     * Saves a new playlist or updates an existing playlist with the same ID.
     *
     * @param userId   the user identifier
     * @param playlist the playlist to save
     */
    void savePlaylist(String userId, Playlist playlist);

    /**
     * Deletes a playlist by ID for the given user.
     *
     * @param userId     the user identifier
     * @param playlistId the playlist identifier
     * @return true if a playlist was removed, false otherwise
     */
    boolean deletePlaylist(String userId, String playlistId);
}