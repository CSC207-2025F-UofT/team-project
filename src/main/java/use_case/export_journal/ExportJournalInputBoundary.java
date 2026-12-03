package use_case.export_journal;

/**
 * Input boundary for the Export Trip Journal use case.
 */
public interface ExportJournalInputBoundary {

    /**
     * Exports every journal entry of a trip to a file.
     * @param inputData the trip and where to export it
     */
    void execute(ExportJournalInputData inputData);
}
