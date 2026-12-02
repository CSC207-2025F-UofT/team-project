package use_case.generate_playlist;

import entity.Song;
import java.util.List;

/**
 * Gateway for reading a user's imported liked songs.
 */
public interface LikedSongsDataAccessInterface {

    /**
     * Returns the imported liked songs for the given username.
     *
     * @param username the logged-in user's username
     * @return list of liked songs (empty if none imported)
     */
    List<Song> getLikedSongs(String username);
}