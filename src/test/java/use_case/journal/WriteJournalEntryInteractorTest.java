package use_case.journal;

import data_access.InMemoryJournalDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.JournalEntry;
import entity.Location;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WriteJournalEntryInteractorTest {

    private static final LocalDate DAY = LocalDate.of(2026, 7, 2);

    private final InMemoryTripDataAccessObject trips = createTrips();
    private final InMemoryJournalDataAccessObject journal =
            new InMemoryJournalDataAccessObject();
    private final TestPresenter presenter = new TestPresenter();

    // Pretends to copy each photo into app storage.
    private final PhotoStorage photoStorage = path -> "stored/" + path;

    private final WriteJournalEntryInteractor interactor =
            new WriteJournalEntryInteractor(journal, trips, photoStorage, presenter);

    @Test
    void testSaveEntryWithPhotosAndLocation() {
        interactor.execute(new WriteJournalEntryInputData(
                "user-001", "trip-001", DAY, "Visited the CN Tower.",
                List.of("a.jpg", "b.PNG"), "CN Tower", 43.64, -79.39));

        assertNull(presenter.errorMessage);
        assertFalse(presenter.successData.isReplacedExisting());
        assertEquals(List.of("stored/a.jpg", "stored/b.PNG"),
                presenter.successData.getStoredPhotoPaths());

        JournalEntry saved = journal.findByTripAndDate("trip-001", DAY);
        assertEquals("Visited the CN Tower.", saved.getText());
        assertEquals(List.of("stored/a.jpg", "stored/b.PNG"), saved.getPhotoPaths());
        assertEquals(new Location("CN Tower", 43.64, -79.39), saved.getLocation());
    }

    @Test
    void testSaveEntryWithoutLocation() {
        interactor.execute(input("user-001", DAY, "Quiet day.", List.of()));

        assertNull(presenter.errorMessage);
        assertNull(journal.findByTripAndDate("trip-001", DAY).getLocation());
    }

    @Test
    void testSavingSameDateReplacesEntry() {
        interactor.execute(input("user-001", DAY, "First draft.", List.of()));
        interactor.execute(input("user-001", DAY, "Second draft.", List.of()));

        assertTrue(presenter.successData.isReplacedExisting());
        assertEquals("Second draft.",
                journal.findByTripAndDate("trip-001", DAY).getText());
    }

    @Test
    void testTripNotFound() {
        interactor.execute(new WriteJournalEntryInputData(
                "user-001", "missing-trip", DAY, "Text.", List.of(), null, null, null));

        assertEquals("Trip not found.", presenter.errorMessage);
    }

    @Test
    void testCannotWriteInAnotherUsersJournal() {
        interactor.execute(input("user-002", DAY, "Text.", List.of()));

        assertEquals("You cannot write in another user's journal.", presenter.errorMessage);
        assertTrue(journal.findByTripId("trip-001").isEmpty());
    }

    @Test
    void testDateMustBeDuringTheTrip() {
        interactor.execute(input("user-001", LocalDate.of(2026, 8, 1), "Text.", List.of()));

        assertEquals("Pick a date between 2026-07-01 and 2026-07-05.", presenter.errorMessage);
    }

    @Test
    void testTextCannotBeEmpty() {
        interactor.execute(input("user-001", DAY, "   ", List.of()));

        assertEquals("Write something before saving.", presenter.errorMessage);
    }

    @Test
    void testAtMostThreePhotos() {
        interactor.execute(input("user-001", DAY, "Text.",
                List.of("1.jpg", "2.jpg", "3.jpg", "4.jpg")));

        assertEquals("You can attach at most 3 photos.", presenter.errorMessage);
    }

    @Test
    void testRejectsUnsupportedFile() {
        interactor.execute(input("user-001", DAY, "Text.", List.of("C:\\docs\\notes.pdf")));

        assertEquals("notes.pdf is not a supported image (jpg, jpeg, png, gif).",
                presenter.errorMessage);
    }

    @Test
    void testPhotoCopyFails() {
        PhotoStorage brokenStorage = path -> {
            throw new IOException("disk full");
        };
        WriteJournalEntryInteractor failing =
                new WriteJournalEntryInteractor(journal, trips, brokenStorage, presenter);

        failing.execute(input("user-001", DAY, "Text.", List.of("photos/beach.jpg")));

        assertEquals("Could not save photo beach.jpg.", presenter.errorMessage);
        assertTrue(journal.findByTripId("trip-001").isEmpty());
    }

    @Test
    void testInvalidLocation() {
        interactor.execute(new WriteJournalEntryInputData(
                "user-001", "trip-001", DAY, "Text.", List.of(), "Nowhere", 200.0, 0.0));

        assertEquals("That location is not valid. Search for it again.", presenter.errorMessage);
    }

    private static WriteJournalEntryInputData input(
            String userId, LocalDate date, String text, List<String> photos) {

        return new WriteJournalEntryInputData(
                userId, "trip-001", date, text, photos, null, null, null);
    }

    private static InMemoryTripDataAccessObject createTrips() {
        InMemoryTripDataAccessObject trips = new InMemoryTripDataAccessObject();
        trips.save(new Trip("trip-001", "user-001", "Toronto",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 5)));
        return trips;
    }

    private static class TestPresenter implements WriteJournalEntryOutputBoundary {

        private WriteJournalEntryOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(WriteJournalEntryOutputData outputData) {
            successData = outputData;
            errorMessage = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
