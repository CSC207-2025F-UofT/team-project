package use_case.generate_playlist;

/**
 * Input boundary for the Generate Personalized Playlist use case.
 */
public interface GeneratePlaylistInputBoundary {

    /**
     * Executes personalized playlist generation with the given input parameters.
     *
     * @param inputData user-specified filters, name, and target size
     */
    void execute(GeneratePlaylistInputData inputData);
}