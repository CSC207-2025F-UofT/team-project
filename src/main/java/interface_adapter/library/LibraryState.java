package interface_adapter.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * State for the Library sidebar view.
 */
public class LibraryState {

    private List<PlaylistItem> playlists = Collections.emptyList();
    private String activePlaylistId = "";
    private String statusMessage = "";
    private String errorMessage = "";

    public List<PlaylistItem> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(List<PlaylistItem> playlists) {
        this.playlists = playlists == null
                ? Collections.<PlaylistItem>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(playlists));
    }

    public String getActivePlaylistId() {
        return activePlaylistId;
    }

    public void setActivePlaylistId(String activePlaylistId) {
        this.activePlaylistId = activePlaylistId == null ? "" : activePlaylistId;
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