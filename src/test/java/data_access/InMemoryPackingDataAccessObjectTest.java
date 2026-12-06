package data_access;

import entity.PackingItem;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryPackingDataAccessObjectTest {

    @Test
    void testSaveAndFindById() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        PackingItem item = createItem(
                "item-001", "trip-001", "Passport");

        dao.save(item);

        PackingItem result = dao.findById("item-001");

        assertNotNull(result);
        assertEquals("Passport", result.getName());
        assertEquals("trip-001", result.getTripId());
    }

    @Test
    void testFindByTripId() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        dao.save(createItem(
                "item-001", "trip-001", "Passport"));

        dao.save(createItem(
                "item-002", "trip-001", "Charger"));

        dao.save(createItem(
                "item-003", "trip-002", "Clothes"));

        List<PackingItem> result =
                dao.findByTripId("trip-001");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                item -> item.getTripId().equals("trip-001")));
    }

    @Test
    void testDeleteItem() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        dao.save(createItem(
                "item-001", "trip-001", "Passport"));

        dao.delete("item-001");

        assertNull(dao.findById("item-001"));
    }

    @Test
    void testUpdatePackedStatus() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        dao.save(createItem(
                "item-001", "trip-001", "Passport"));

        PackingItem item = dao.findById("item-001");
        item.setPacked(true);

        // Changes must be saved explicitly.
        assertFalse(dao.findById("item-001").isPacked());

        dao.save(item);

        assertTrue(dao.findById("item-001").isPacked());
    }

    @Test
    void testUpdateExistingItem() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        dao.save(createItem(
                "item-001", "trip-001", "Passport"));

        dao.save(new PackingItem(
                "item-001",
                "trip-001",
                "Travel Passport",
                1,
                false
        ));

        assertEquals(
                "Travel Passport",
                dao.findById("item-001").getName());

        assertEquals(
                1,
                dao.findByTripId("trip-001").size());
    }

    @Test
    void testMissingItem() {
        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        assertNull(dao.findById("missing-id"));
        assertTrue(dao.findByTripId("trip-001").isEmpty());
    }

    private PackingItem createItem(
            String itemId,
            String tripId,
            String name) {

        return new PackingItem(
                itemId,
                tripId,
                name,
                1,
                false
        );
    }

    @Test
    void testDeleteAllItemsForTrip() {

        InMemoryPackingDataAccessObject dao =
                new InMemoryPackingDataAccessObject();

        dao.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, false));

        dao.save(new PackingItem(
                "item-002", "trip-001", "Charger", 2, true));

        dao.save(new PackingItem(
                "item-003", "trip-002", "Clothes", 3, false));

        dao.deleteByTripId("trip-001");

        assertTrue(dao.findByTripId("trip-001").isEmpty());

        assertNull(dao.findById("item-001"));
        assertNull(dao.findById("item-002"));

        // Other trips must remain untouched.
        assertNotNull(dao.findById("item-003"));
    }

}
