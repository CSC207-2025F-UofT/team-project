package use_case.generate_playlist;

/**
 * Output boundary for the Generate Personalized Playlist use case.
 */
public interface GeneratePlaylistOutputBoundary {

    /**
     * Prepares the success view with the generated playlist and match breakdown.
     *
     * @param outputData the generated playlist data
     */
    void prepareSuccessView(GeneratePlaylistOutputData outputData);

    /**
     * Prepares the failure view for use case extensions (2a, 3a, 4a, 7a).
     *
     * @param errorMessage explanation shown to the user
     */
    void prepareFailView(String errorMessage);
}