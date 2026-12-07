package interface_adapter.journal;

import use_case.journal.WriteJournalEntryInputBoundary;
import use_case.journal.WriteJournalEntryInputData;

import java.time.LocalDate;
import java.util.List;

public class WriteJournalEntryController {

    private final WriteJournalEntryInputBoundary interactor;

    public WriteJournalEntryController(
            WriteJournalEntryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String tripId,
            LocalDate date,
            String text,
            List<String> photoPaths,
            String locationName,
            Double latitude,
            Double longitude) {

        interactor.execute(new WriteJournalEntryInputData(
                userId,
                tripId,
                date,
                text,
                photoPaths,
                locationName,
                latitude,
                longitude));
    }
}
