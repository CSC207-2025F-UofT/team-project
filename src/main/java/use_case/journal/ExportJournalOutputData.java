package use_case.journal;

public class ExportJournalOutputData {

    private final int entryCount;
    private final String destinationPath;

    public ExportJournalOutputData(int entryCount, String destinationPath) {
        this.entryCount = entryCount;
        this.destinationPath = destinationPath;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public String getDestinationPath() {
        return destinationPath;
    }
}
