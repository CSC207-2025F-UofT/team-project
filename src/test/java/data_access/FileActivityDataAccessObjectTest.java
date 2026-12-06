package data_access;

import entity.Activity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class FileActivityDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndReload() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        dao.save(createActivity(
                "a1", "trip-001", "Temple"));

        FileActivityDataAccessObject reloaded =
                new FileActivityDataAccessObject(file);

        Activity activity = reloaded.findById("a1");

        assertNotNull(activity);
        assertEquals("Temple", activity.getName());
        assertEquals("trip-001", activity.getTripId());
        assertEquals(LocalDate.of(2027, 1, 10),
                activity.getDate());
        assertEquals(LocalTime.of(9, 0),
                activity.getStartTime());
    }

    @Test
    void testUpdatePersists() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        dao.save(createActivity(
                "a1", "trip-001", "Temple"));

        dao.save(createActivity(
                "a1", "trip-001", "Museum"));

        FileActivityDataAccessObject reloaded =
                new FileActivityDataAccessObject(file);

        assertEquals("Museum",
                reloaded.findById("a1").getName());
    }

    @Test
    void testDeletePersists() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        dao.save(createActivity(
                "a1", "trip-001", "Temple"));

        dao.delete("a1");

        FileActivityDataAccessObject reloaded =
                new FileActivityDataAccessObject(file);

        assertNull(reloaded.findById("a1"));
    }

    @Test
    void testDeleteByTripIdPreservesOtherTrips() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        dao.save(createActivity(
                "a1", "trip-001", "Temple"));

        dao.save(createActivity(
                "a2", "trip-001", "Museum"));

        dao.save(createActivity(
                "a3", "trip-002", "Shopping"));

        dao.deleteByTripId("trip-001");

        FileActivityDataAccessObject reloaded =
                new FileActivityDataAccessObject(file);

        assertTrue(
                reloaded.findByTripId("trip-001").isEmpty());

        assertEquals(1,
                reloaded.findByTripId("trip-002").size());
    }

    @Test
    void testMissingFileStartsEmpty() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        assertNull(dao.findById("missing"));
        assertTrue(
                dao.findByTripId("trip-001").isEmpty());

        assertFalse(Files.exists(file));
    }

    @Test
    void testCorruptedJsonRejected() throws Exception {
        Path file = tempDir.resolve("activities.json");

        Files.writeString(file, "invalid JSON");

        assertThrows(
                IllegalStateException.class,
                () -> new FileActivityDataAccessObject(file));
    }

    @Test
    void testDateAndTimePersistExactly() {
        Path file = tempDir.resolve("activities.json");

        FileActivityDataAccessObject dao =
                new FileActivityDataAccessObject(file);

        Activity original = new Activity(
                "a1",
                "trip-001",
                "Dinner",
                LocalDate.of(2027, 1, 12),
                LocalTime.of(18, 30),
                LocalTime.of(20, 15),
                "Shibuya",
                "Dinner reservation"
        );

        dao.save(original);

        FileActivityDataAccessObject reloaded =
                new FileActivityDataAccessObject(file);

        Activity found = reloaded.findById("a1");

        assertEquals(original.getDate(), found.getDate());
        assertEquals(original.getStartTime(),
                found.getStartTime());
        assertEquals(original.getEndTime(),
                found.getEndTime());
        assertEquals(original.getDescription(),
                found.getDescription());
    }

    private Activity createActivity(
            String id, String tripId, String name) {

        return new Activity(
                id,
                tripId,
                name,
                LocalDate.of(2027, 1, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                "Tokyo",
                "Test activity"
        );
    }
}
