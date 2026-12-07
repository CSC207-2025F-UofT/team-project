package use_case.journal;

import data_access.InMemoryJournalDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.JournalEntry;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExportJournalInteractorTest {

    private static final LocalDate DAY_ONE = LocalDate.of(2026, 7, 1);
    private static final LocalDate DAY_TWO = LocalDate.of(2026, 7, 2);

    private final InMemoryTripDataAccessObject trips = createTrips();
    private final InMemoryJournalDataAccessObject journal =
            new InMemoryJournalDataAccessObject();
    private final FakeExporter exporter = new FakeExporter();
    private final TestPresenter presenter = new TestPresenter();

    private final ExportJournalInteractor interactor =
            new ExportJournalInteractor(journal, trips, exporter, presenter);

    @Test
    void testExportsEntriesInDateOrder() {
        journal.save(new JournalEntry("trip-001", DAY_TWO, "Second day."));
        journal.save(new JournalEntry("trip-001", DAY_ONE, "First day."));
        journal.save(new JournalEntry("trip-002", DAY_ONE, "Another trip."));

        interactor.execute(new ExportJournalInputData("user-001", "trip-001", "out.html"));

        assertNull(presenter.errorMessage);
        assertEquals(2, presenter.successData.getEntryCount());
        assertEquals("out.html", presenter.successData.getDestinationPath());

        assertEquals("Toronto", exporter.trip.getDestination());
        assertEquals(DAY_ONE, exporter.entries.get(0).getDate());
        assertEquals(DAY_TWO, exporter.entries.get(1).getDate());
    }

    @Test
    void testNoEntriesToExport() {
        interactor.execute(new ExportJournalInputData("user-001", "trip-001", "out.html"));

        assertEquals("This trip has no journal entries to export.", presenter.errorMessage);
        assertNull(exporter.entries);
    }

    @Test
    void testTripNotFound() {
        interactor.execute(new ExportJournalInputData("user-001", "missing-trip", "out.html"));

        assertEquals("Trip not found.", presenter.errorMessage);
    }

    @Test
    void testCannotExportAnotherUsersJournal() {
        journal.save(new JournalEntry("trip-001", DAY_ONE, "Private."));

        interactor.execute(new ExportJournalInputData("user-002", "trip-001", "out.html"));

        assertEquals("You cannot export another user's journal.", presenter.errorMessage);
        assertNull(exporter.entries);
    }

    @Test
    void testDestinationIsRequired() {
        interactor.execute(new ExportJournalInputData("user-001", "trip-001", " "));

        assertEquals("Choose where to save the export.", presenter.errorMessage);
    }

    @Test
    void testExportFails() {
        journal.save(new JournalEntry("trip-001", DAY_ONE, "Text."));
        exporter.fails = true;

        interactor.execute(new ExportJournalInputData("user-001", "trip-001", "out.html"));

        assertEquals("Could not export the journal.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    private static InMemoryTripDataAccessObject createTrips() {
        InMemoryTripDataAccessObject trips = new InMemoryTripDataAccessObject();
        trips.save(new Trip("trip-001", "user-001", "Toronto",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 5)));
        return trips;
    }

    private static class FakeExporter implements JournalExporter {

        private Trip trip;
        private List<JournalEntry> entries;
        private boolean fails;

        @Override
        public void export(Trip trip, List<JournalEntry> entries, String destinationPath)
                throws IOException {

            if (fails) {
                throw new IOException("disk full");
            }
            this.trip = trip;
            this.entries = entries;
        }
    }

    private static class TestPresenter implements ExportJournalOutputBoundary {

        private ExportJournalOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(ExportJournalOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
