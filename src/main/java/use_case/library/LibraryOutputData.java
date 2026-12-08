package use_case.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Output data containing the updated list of collections in the user's library.
 */
public class LibraryOutputData {

    private final List<PlaylistSummary> playlists;
    private final String statusMessage;

    /**
     * Creates output data for the library sidebar.
     *
     * @param playlists     ordered list of playlist summaries
     * @param statusMessage optional confirmation message for the user
     */
    public LibraryOutputData(List<PlaylistSummary> playlists, String statusMessage) {
        this.playlists = playlists == null
                ? Collections.<PlaylistSummary>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(playlists));
        this.statusMessage = statusMessage == null ? "" : statusMessage;
    }

    public List<PlaylistSummary> getPlaylists() {
        return playlists;
    }

    public String getStatusMessage() {
        return statusMessage;
    }
}