package use_case.export_journal;

import data_access.InMemoryJournalDataAccessObject;
import entity.JournalEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExportJournalInteractorTest {
    private static final String TRIP = "tokyo-2026";
    private static final String DESTINATION = "C:\\exports\\tokyo.html";

    private InMemoryJournalDataAccessObject journal;
    private FakeExporter exporter;
    private RecordingPresenter presenter;

    @BeforeEach
    void setUp() {
        journal = new InMemoryJournalDataAccessObject();
        exporter = new FakeExporter();
        presenter = new RecordingPresenter();
    }

    private void run(String tripId, String destination, boolean replaceExisting) {
        new ExportJournalInteractor(journal, exporter, presenter)
                .execute(new ExportJournalInputData(tripId, destination, replaceExisting));
    }

    @Test
    void exportsTripEntriesInDateOrder() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 3), "Day three."));
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 2), "Day two."));

        run(TRIP, DESTINATION, false);

        assertNull(presenter.error);
        assertEquals(3, presenter.output.getEntryCount());
        assertEquals(DESTINATION, presenter.output.getDestinationPath());
        assertEquals(DESTINATION, exporter.exportedTo);
        List<String> texts = new ArrayList<>();
        for (JournalEntry entry : exporter.exportedEntries) {
            texts.add(entry.getText());
        }
        assertEquals(List.of("Day one.", "Day two.", "Day three."), texts);
    }

    @Test
    void leavesOutOtherTripsEntries() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Mine."));
        journal.save(new JournalEntry("paris-2025", LocalDate.of(2025, 5, 1), "Another trip."));

        run(TRIP, DESTINATION, false);

        assertEquals(1, presenter.output.getEntryCount());
        assertEquals("Mine.", exporter.exportedEntries.get(0).getText());
    }

    @Test
    void reportsMissingPhotos() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));
        exporter.missingPhotosToReport = 2;

        run(TRIP, DESTINATION, false);

        assertEquals(2, presenter.output.getMissingPhotoCount());
    }

    @Test
    void failsWhenTripHasNoEntries() {
        run(TRIP, DESTINATION, false);

        assertEquals("This trip has no journal entries to export.", presenter.error);
        assertNull(exporter.exportedTo);
    }

    @Test
    void asksBeforeReplacingAnExistingFile() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));
        exporter.fileExists = true;

        run(TRIP, DESTINATION, false);

        assertEquals(DESTINATION, presenter.confirmReplacePath);
        assertNull(presenter.output);
        assertNull(exporter.exportedTo);
    }

    @Test
    void replacesExistingFileOnceUserAgrees() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));
        exporter.fileExists = true;

        run(TRIP, DESTINATION, true);

        assertNull(presenter.confirmReplacePath);
        assertEquals(DESTINATION, exporter.exportedTo);
        assertEquals(1, presenter.output.getEntryCount());
    }

    @Test
    void reportsFileThatCannotBeWritten() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));
        exporter.failWith = new IOException("access denied");

        run(TRIP, DESTINATION, false);

        assertEquals("Could not export to tokyo.html.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void rejectsMissingTrip() {
        run("", DESTINATION, false);

        assertEquals("Choose a trip first.", presenter.error);
    }

    @Test
    void rejectsMissingDestination() {
        journal.save(new JournalEntry(TRIP, LocalDate.of(2026, 7, 1), "Day one."));

        run(TRIP, "  ", false);

        assertEquals("Choose where to save the export.", presenter.error);
        assertNull(exporter.exportedTo);
    }

    /** Records what it was asked to export instead of writing a file. */
    private static class FakeExporter implements JournalExporter {
        private boolean fileExists;
        private int missingPhotosToReport;
        private IOException failWith;
        private String exportedTo;
        private List<JournalEntry> exportedEntries = new ArrayList<>();

        @Override
        public boolean exists(String destinationPath) {
            return fileExists;
        }

        @Override
        public int export(String tripId, List<JournalEntry> entries, String destinationPath) throws IOException {
            if (failWith != null) {
                throw failWith;
            }
            exportedTo = destinationPath;
            exportedEntries = new ArrayList<>(entries);
            return missingPhotosToReport;
        }
    }

    /** Records what the interactor sent to the presenter. */
    private static class RecordingPresenter implements ExportJournalOutputBoundary {
        private ExportJournalOutputData output;
        private String confirmReplacePath;
        private String error;

        @Override
        public void prepareSuccessView(ExportJournalOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareConfirmReplaceView(String destinationPath) {
            confirmReplacePath = destinationPath;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
