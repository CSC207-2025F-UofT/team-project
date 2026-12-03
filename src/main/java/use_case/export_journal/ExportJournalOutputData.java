package use_case.export_journal;

/**
 * The result of a finished export, as reported back to the presenter.
 */
public class ExportJournalOutputData {
    private final String tripId;
    private final String destinationPath;
    private final int entryCount;
    private final int missingPhotoCount;

    /**
     * Creates the output data.
     * @param tripId the trip whose journal was exported
     * @param destinationPath the file the journal was exported to
     * @param entryCount how many entries were exported
     * @param missingPhotoCount how many photos were left out because their file was missing
     */
    public ExportJournalOutputData(String tripId, String destinationPath, int entryCount, int missingPhotoCount) {
        this.tripId = tripId;
        this.destinationPath = destinationPath;
        this.entryCount = entryCount;
        this.missingPhotoCount = missingPhotoCount;
    }

    public String getTripId() {
        return tripId;
    }

    public String getDestinationPath() {
        return destinationPath;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public int getMissingPhotoCount() {
        return missingPhotoCount;
    }
}
