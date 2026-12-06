package data_access;

import entity.PackingItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FilePackingDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndReload() {
        Path file = tempDir.resolve("packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, false));

        FilePackingDataAccessObject reloaded =
                new FilePackingDataAccessObject(file);

        PackingItem item = reloaded.findById("item-001");

        assertNotNull(item);
        assertEquals("Passport", item.getName());
        assertEquals("trip-001", item.getTripId());
        assertEquals(1, item.getQuantity());
        assertFalse(item.isPacked());
    }

    @Test
    void testPackedStatusPersists() {
        Path file = tempDir.resolve("packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, false));

        PackingItem item = dao.findById("item-001");
        item.setPacked(true);
        dao.save(item);

        FilePackingDataAccessObject reloaded =
                new FilePackingDataAccessObject(file);

        assertTrue(reloaded.findById("item-001").isPacked());
    }

    @Test
    void testFindByTripIdAfterReload() {
        Path file = tempDir.resolve("packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, false));

        dao.save(new PackingItem(
                "item-002", "trip-001", "Charger", 1, true));

        dao.save(new PackingItem(
                "item-003", "trip-002", "Clothes", 2, false));

        FilePackingDataAccessObject reloaded =
                new FilePackingDataAccessObject(file);

        assertEquals(2,
                reloaded.findByTripId("trip-001").size());

        assertEquals(1,
                reloaded.findByTripId("trip-002").size());
    }

    @Test
    void testDeletePersists() {
        Path file = tempDir.resolve("packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, false));

        dao.delete("item-001");

        FilePackingDataAccessObject reloaded =
                new FilePackingDataAccessObject(file);

        assertNull(reloaded.findById("item-001"));
    }

    @Test
    void testMissingFileStartsEmpty() {
        Path file = tempDir.resolve("new-packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        assertTrue(dao.findByTripId("trip-001").isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void testCorruptedFileIsRejected() throws Exception {
        Path file = tempDir.resolve("packing.json");

        Files.writeString(file, "not valid JSON");

        assertThrows(
                IllegalStateException.class,
                () -> new FilePackingDataAccessObject(file)
        );
    }

    @Test
    void testDeleteByTripIdPersists() {

        Path file = tempDir.resolve("packing.json");

        FilePackingDataAccessObject dao =
                new FilePackingDataAccessObject(file);

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, true));

        dao.save(new PackingItem(
                "item-002", "trip-001", "Charger", 2, false));

        dao.save(new PackingItem(
                "item-003", "trip-002", "Clothes", 3, false));

        dao.deleteByTripId("trip-001");

        // Simulate restarting the application.
        FilePackingDataAccessObject reloaded =
                new FilePackingDataAccessObject(file);

        assertTrue(reloaded.findByTripId("trip-001").isEmpty());

        assertNull(reloaded.findById("item-001"));
        assertNull(reloaded.findById("item-002"));

        assertNotNull(reloaded.findById("item-003"));
        assertEquals(1,
                reloaded.findByTripId("trip-002").size());
    }

}
