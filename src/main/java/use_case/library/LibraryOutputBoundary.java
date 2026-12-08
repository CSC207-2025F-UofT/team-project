package use_case.library;

/**
 * Output boundary for the Library use case.
 */
public interface LibraryOutputBoundary {

    /**
     * Updates the library sidebar with the latest playlist summaries and status message.
     *
     * @param outputData the updated library data
     */
    void presentLibrary(LibraryOutputData outputData);

    /**
     * Displays the tracks belonging to the opened playlist.
     *
     * @param outputData the selected playlist and its tracks
     */
    void presentPlaylistTracks(PlaylistTracksOutputData outputData);

    /**
     * Presents a user-facing error message when a library action cannot complete.
     *
     * @param errorMessage explanation of the failure
     */
    void prepareFailView(String errorMessage);
}