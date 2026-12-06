package data_visualizer_app.use_case.export;

/**
 * Output boundary for the export use case.
 */
public interface SaveDataOutputBoundary {

    /**
     * Prepares the success view after a successful export.
     *
     * @param outputData the success data
     */
    void prepareSuccessView(SaveDataOutputData outputData);

    /**
     * Prepares the failure view if the export fails.
     *
     * @param errorMessage the error message
     */
    void prepareFailView(String errorMessage);
}
