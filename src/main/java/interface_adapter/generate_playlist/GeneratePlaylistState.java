package interface_adapter.generate_playlist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds UI state for the Generate Personalized Playlist screen.
 */
public class GeneratePlaylistState {

    private String playlistName = "";
    private String genreFilter = "";
    private String artistFilter = "";
    private int playlistSize = 15;
    private List<GeneratePlaylistRow> rows = Collections.emptyList();
    private String statusMessage = "";
    private String errorMessage = "";

    public GeneratePlaylistState() {
    }

    public GeneratePlaylistState(GeneratePlaylistState copy) {
        this.playlistName = copy.playlistName;
        this.genreFilter = copy.genreFilter;
        this.artistFilter = copy.artistFilter;
        this.playlistSize = copy.playlistSize;
        this.rows = Collections.unmodifiableList(new ArrayList<>(copy.rows));
        this.statusMessage = copy.statusMessage;
        this.errorMessage = copy.errorMessage;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public void setPlaylistName(String playlistName) {
        this.playlistName = playlistName == null ? "" : playlistName;
    }

    public String getGenreFilter() {
        return genreFilter;
    }

    public void setGenreFilter(String genreFilter) {
        this.genreFilter = genreFilter == null ? "" : genreFilter;
    }

    public String getArtistFilter() {
        return artistFilter;
    }

    public void setArtistFilter(String artistFilter) {
        this.artistFilter = artistFilter == null ? "" : artistFilter;
    }

    public int getPlaylistSize() {
        return playlistSize;
    }

    public void setPlaylistSize(int playlistSize) {
        this.playlistSize = playlistSize;
    }

    public List<GeneratePlaylistRow> getRows() {
        return rows;
    }

    public void setRows(List<GeneratePlaylistRow> rows) {
        this.rows = rows == null
                ? Collections.<GeneratePlaylistRow>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(rows));
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage == null ? "" : statusMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage == null ? "" : errorMessage;
    }
}