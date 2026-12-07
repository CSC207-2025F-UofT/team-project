package use_case.journal;

import entity.JournalEntry;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Use Case 3: exports every journal entry of a trip, in date order, to a file.
 */
public class ExportJournalInteractor
        implements ExportJournalInputBoundary {

    private final JournalGateway journalGateway;
    private final TripGateway tripGateway;
    private final JournalExporter exporter;
    private final ExportJournalOutputBoundary presenter;

    public ExportJournalInteractor(
            JournalGateway journalGateway,
            TripGateway tripGateway,
            JournalExporter exporter,
            ExportJournalOutputBoundary presenter) {

        this.journalGateway = journalGateway;
        this.tripGateway = tripGateway;
        this.exporter = exporter;
        this.presenter = presenter;
    }

    @Override
    public void execute(ExportJournalInputData inputData) {

        Trip trip = tripGateway.findById(inputData.getTripId());

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot export another user's journal.");
            return;
        }

        String destination = inputData.getDestinationPath();

        if (destination == null || destination.trim().isEmpty()) {
            presenter.prepareFailView("Choose where to save the export.");
            return;
        }

        List<JournalEntry> entries =
                new ArrayList<>(journalGateway.findByTripId(trip.getTripId()));

        if (entries.isEmpty()) {
            presenter.prepareFailView(
                    "This trip has no journal entries to export.");
            return;
        }

        entries.sort(Comparator.comparing(JournalEntry::getDate));

        try {
            exporter.export(trip, entries, destination);
        } catch (IOException e) {
            presenter.prepareFailView("Could not export the journal.");
            return;
        }

        presenter.prepareSuccessView(
                new ExportJournalOutputData(entries.size(), destination));
    }
}
