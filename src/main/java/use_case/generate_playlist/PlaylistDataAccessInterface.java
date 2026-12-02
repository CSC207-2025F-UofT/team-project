package use_case.generate_playlist;

import entity.Playlist;
import java.util.List;

/**
 * Gateway for persisting and loading generated playlists across sessions.
 */
public interface PlaylistDataAccessInterface {

    /**
     * Saves a generated playlist for the given user.
     *
     * @param username the owner's username
     * @param playlist the playlist to persist
     */
    void savePlaylist(String username, Playlist playlist);

    /**
     * Loads all saved playlists for the given user.
     *
     * @param username the owner's username
     * @return list of persisted playlists
     */
    List<Playlist> getPlaylists(String username);
}