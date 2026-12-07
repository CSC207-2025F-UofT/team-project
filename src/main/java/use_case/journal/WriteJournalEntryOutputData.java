package use_case.journal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WriteJournalEntryOutputData {

    private final LocalDate date;
    private final List<String> storedPhotoPaths;
    private final boolean replacedExisting;

    public WriteJournalEntryOutputData(
            LocalDate date,
            List<String> storedPhotoPaths,
            boolean replacedExisting) {

        this.date = date;
        this.storedPhotoPaths = new ArrayList<>(storedPhotoPaths);
        this.replacedExisting = replacedExisting;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<String> getStoredPhotoPaths() {
        return new ArrayList<>(storedPhotoPaths);
    }

    public boolean isReplacedExisting() {
        return replacedExisting;
    }
}
