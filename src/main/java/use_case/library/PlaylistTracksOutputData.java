package use_case.library;

import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Output data containing the tracks of a selected library playlist.
 */
public class PlaylistTracksOutputData {

    private final String playlistId;
    private final String playlistName;
    private final List<Song> songs;
    private final boolean editable;

    /**
     * Creates output data for displaying a playlist's songs.
     *
     * @param playlistId   the playlist identifier (blank if clearing the view)
     * @param playlistName the playlist display name
     * @param songs        the tracks inside the playlist
     * @param editable     whether songs can be removed from this collection
     */
    public PlaylistTracksOutputData(String playlistId,
                                    String playlistName,
                                    List<Song> songs,
                                    boolean editable) {
        this.playlistId = playlistId == null ? "" : playlistId;
        this.playlistName = playlistName == null ? "" : playlistName;
        this.songs = songs == null
                ? Collections.<Song>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(songs));
        this.editable = editable;
    }

    public String getPlaylistId() {
        return playlistId;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public List<Song> getSongs() {
        return songs;
    }

    public boolean isEditable() {
        return editable;
    }
}