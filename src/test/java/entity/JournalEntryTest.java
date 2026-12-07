package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class JournalEntryTest {

    private static final LocalDate DAY = LocalDate.of(2026, 7, 1);

    @Test
    void testHoldsAtMostThreePhotos() {
        JournalEntry entry = new JournalEntry("trip-001", DAY, "Text.");
        entry.addPhotoPath("1.jpg");
        entry.addPhotoPath("2.jpg");
        entry.addPhotoPath("3.jpg");

        assertThrows(IllegalStateException.class,
                () -> entry.addPhotoPath("4.jpg"));
        assertEquals(3, entry.getPhotoPaths().size());
    }

    @Test
    void testPhotoListCannotBeChangedFromOutside() {
        JournalEntry entry = new JournalEntry("trip-001", DAY, "Text.");

        entry.getPhotoPaths().add("x.jpg");

        assertTrue(entry.getPhotoPaths().isEmpty());
    }

    @Test
    void testLocationIsOptional() {
        JournalEntry entry = new JournalEntry("trip-001", DAY, "Text.");
        assertNull(entry.getLocation());

        entry.setLocation(new Location("CN Tower", 43.64, -79.39));
        assertEquals("CN Tower", entry.getLocation().getName());

        entry.setLocation(null);
        assertNull(entry.getLocation());
    }

    @Test
    void testRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new JournalEntry(null, DAY, "Text."));
        assertThrows(IllegalArgumentException.class,
                () -> new JournalEntry("trip-001", null, "Text."));
        assertThrows(IllegalArgumentException.class,
                () -> new JournalEntry("trip-001", DAY, "  "));
    }
}
