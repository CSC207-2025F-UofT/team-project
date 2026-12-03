package use_case.export_journal;

import entity.JournalEntry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Exports every journal entry of a trip, in date order, to a file the user chose.
 */
public class ExportJournalInteractor implements ExportJournalInputBoundary {
    private final ExportJournalDataAccessInterface journalDataAccess;
    private final JournalExporter exporter;
    private final ExportJournalOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param journalDataAccess where the trip's entries are read from
     * @param exporter what writes the export file
     * @param presenter what shows the result
     */
    public ExportJournalInteractor(ExportJournalDataAccessInterface journalDataAccess,
                                   JournalExporter exporter,
                                   ExportJournalOutputBoundary presenter) {
        this.journalDataAccess = journalDataAccess;
        this.exporter = exporter;
        this.presenter = presenter;
    }

    @Override
    public void execute(ExportJournalInputData inputData) {
        String tripId = inputData.getTripId();
        String destination = inputData.getDestinationPath();
        if (tripId == null || tripId.isBlank()) {
            presenter.prepareFailView("Choose a trip first.");
            return;
        }
        if (destination == null || destination.isBlank()) {
            presenter.prepareFailView("Choose where to save the export.");
            return;
        }

        List<JournalEntry> entries = new ArrayList<>(journalDataAccess.getEntriesByTrip(tripId));
        if (entries.isEmpty()) {
            presenter.prepareFailView("This trip has no journal entries to export.");
            return;
        }
        entries.sort(Comparator.comparing(JournalEntry::getDate));

        // Never overwrite a file the user has not agreed to replace.
        if (exporter.exists(destination) && !inputData.isReplaceExisting()) {
            presenter.prepareConfirmReplaceView(destination);
            return;
        }

        int missingPhotoCount;
        try {
            missingPhotoCount = exporter.export(tripId, entries, destination);
        }
        catch (IOException e) {
            presenter.prepareFailView("Could not export to " + fileName(destination) + ".");
            return;
        }

        presenter.prepareSuccessView(
                new ExportJournalOutputData(tripId, destination, entries.size(), missingPhotoCount));
    }

    private static String fileName(String path) {
        int separator = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.substring(separator + 1);
    }
}
