package data_access;

import entity.JournalEntry;
import entity.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileJournalDataAccessObjectTest {

    private static final LocalDate DAY = LocalDate.of(2026, 7, 1);

    @TempDir
    Path tempDir;

    @Test
    void testEntrySurvivesReopeningTheFile() {
        Path file = tempDir.resolve("nested").resolve("journal.json");

        JournalEntry entry = new JournalEntry("trip-001", DAY, "Line one.\nLine \"two\".");
        entry.addPhotoPath("photos/a.jpg");
        entry.setLocation(new Location("CN Tower, Toronto", 43.6425637, -79.3870872));
        new FileJournalDataAccessObject(file).save(entry);

        JournalEntry loaded =
                new FileJournalDataAccessObject(file).findByTripAndDate("trip-001", DAY);

        assertEquals("Line one.\nLine \"two\".", loaded.getText());
        assertEquals(List.of("photos/a.jpg"), loaded.getPhotoPaths());
        assertEquals(new Location("CN Tower, Toronto", 43.6425637, -79.3870872),
                loaded.getLocation());
    }

    @Test
    void testEntryWithoutLocation() {
        Path file = tempDir.resolve("journal.json");
        new FileJournalDataAccessObject(file).save(
                new JournalEntry("trip-001", DAY, "No location."));

        JournalEntry loaded =
                new FileJournalDataAccessObject(file).findByTripAndDate("trip-001", DAY);

        assertNull(loaded.getLocation());
    }

    @Test
    void testSavingSameDateReplacesEntry() {
        Path file = tempDir.resolve("journal.json");
        FileJournalDataAccessObject journal = new FileJournalDataAccessObject(file);

        journal.save(new JournalEntry("trip-001", DAY, "Old."));
        journal.save(new JournalEntry("trip-001", DAY, "New."));

        FileJournalDataAccessObject reopened = new FileJournalDataAccessObject(file);
        assertEquals("New.", reopened.findByTripAndDate("trip-001", DAY).getText());
        assertEquals(1, reopened.findByTripId("trip-001").size());
    }

    @Test
    void testFindByTripIdReturnsOnlyThatTrip() {
        FileJournalDataAccessObject journal =
                new FileJournalDataAccessObject(tempDir.resolve("journal.json"));

        journal.save(new JournalEntry("trip-001", DAY, "Mine."));
        journal.save(new JournalEntry("trip-001", DAY.plusDays(1), "Also mine."));
        journal.save(new JournalEntry("trip-002", DAY, "Not mine."));

        assertEquals(2, journal.findByTripId("trip-001").size());
        assertTrue(journal.findByTripId("missing-trip").isEmpty());
    }

    @Test
    void testMissingFileMeansNoEntries() {
        FileJournalDataAccessObject journal =
                new FileJournalDataAccessObject(tempDir.resolve("none.json"));

        assertNull(journal.findByTripAndDate("trip-001", DAY));
    }
}
