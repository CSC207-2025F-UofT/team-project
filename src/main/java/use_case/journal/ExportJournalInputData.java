package use_case.journal;

public class ExportJournalInputData {

    private final String userId;
    private final String tripId;
    private final String destinationPath;

    public ExportJournalInputData(
            String userId,
            String tripId,
            String destinationPath) {

        this.userId = userId;
        this.tripId = tripId;
        this.destinationPath = destinationPath;
    }

    public String getUserId() {
        return userId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getDestinationPath() {
        return destinationPath;
    }
}
