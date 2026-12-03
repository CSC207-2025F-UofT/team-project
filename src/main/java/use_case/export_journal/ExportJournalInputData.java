package use_case.export_journal;

/**
 * What the user chose when exporting a trip's journal.
 */
public class ExportJournalInputData {
    private final String tripId;
    private final String destinationPath;
    private final boolean replaceExisting;

    /**
     * Creates the input data.
     * @param tripId the trip whose journal to export
     * @param destinationPath the file the user chose to export to
     * @param replaceExisting true if the user already agreed to replace the file if it exists
     */
    public ExportJournalInputData(String tripId, String destinationPath, boolean replaceExisting) {
        this.tripId = tripId;
        this.destinationPath = destinationPath;
        this.replaceExisting = replaceExisting;
    }

    public String getTripId() {
        return tripId;
    }

    public String getDestinationPath() {
        return destinationPath;
    }

    public boolean isReplaceExisting() {
        return replaceExisting;
    }
}
