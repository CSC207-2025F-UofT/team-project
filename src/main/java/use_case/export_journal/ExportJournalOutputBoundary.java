package use_case.export_journal;

/**
 * Output boundary for the Export Trip Journal use case.
 */
public interface ExportJournalOutputBoundary {

    /**
     * Shows that the journal was exported.
     * @param outputData what was exported and where
     */
    void prepareSuccessView(ExportJournalOutputData outputData);

    /**
     * Asks the user whether to replace a file that already exists. Nothing has been written yet.
     * @param destinationPath the file that already exists
     */
    void prepareConfirmReplaceView(String destinationPath);

    /**
     * Shows why the journal could not be exported.
     * @param errorMessage a message for the user
     */
    void prepareFailView(String errorMessage);
}
