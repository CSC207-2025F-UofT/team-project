package interface_adapter.export_journal;

import use_case.export_journal.ExportJournalInputBoundary;
import use_case.export_journal.ExportJournalInputData;

/**
 * Turns the view's Export action into a call to the Export Trip Journal use case.
 */
public class ExportJournalController {
    private final ExportJournalInputBoundary interactor;

    public ExportJournalController(ExportJournalInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Exports a trip's journal.
     * @param tripId the trip whose journal to export
     * @param destinationPath the file the user chose
     * @param replaceExisting true if the user agreed to replace the file if it already exists
     */
    public void execute(String tripId, String destinationPath, boolean replaceExisting) {
        interactor.execute(new ExportJournalInputData(tripId, destinationPath, replaceExisting));
    }
}
