package interface_adapter.export_journal;

/**
 * What the export view shows: which trip to export and any message for the user.
 */
public class ExportJournalState {
    private String tripId = "";
    private String errorMessage;
    private String statusMessage;
    private String pendingReplacePath;

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    /**
     * Returns the file the user must agree to replace before the export can go ahead.
     * @return the existing file's path, or null if no answer is needed
     */
    public String getPendingReplacePath() {
        return pendingReplacePath;
    }

    public void setPendingReplacePath(String pendingReplacePath) {
        this.pendingReplacePath = pendingReplacePath;
    }
}
