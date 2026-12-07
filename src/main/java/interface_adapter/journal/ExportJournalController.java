package interface_adapter.journal;

import use_case.journal.ExportJournalInputBoundary;
import use_case.journal.ExportJournalInputData;

public class ExportJournalController {

    private final ExportJournalInputBoundary interactor;

    public ExportJournalController(ExportJournalInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String tripId, String destinationPath) {
        interactor.execute(new ExportJournalInputData(
                userId, tripId, destinationPath));
    }
}
