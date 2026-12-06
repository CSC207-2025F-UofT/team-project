
package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PackingItemTest {

    @Test
    void testCreateValidPackingItem() {

        PackingItem item = new PackingItem(
                "item-001",
                "trip-001",
                "Passport",
                1,
                false
        );

        assertEquals("item-001", item.getItemId());
        assertEquals("trip-001", item.getTripId());
        assertEquals("Passport", item.getName());
        assertEquals(1, item.getQuantity());
        assertFalse(item.isPacked());
    }

    @Test
    void testUpdatePackedStatus() {

        PackingItem item = new PackingItem(
                "item-001",
                "trip-001",
                "Phone charger",
                1,
                false
        );

        item.setPacked(true);
        assertTrue(item.isPacked());

        item.setPacked(false);
        assertFalse(item.isPacked());
    }

    @Test
    void testEmptyItemName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PackingItem(
                        "item-001",
                        "trip-001",
                        "   ",
                        1,
                        false
                )
        );
    }

    @Test
    void testInvalidQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PackingItem(
                        "item-001",
                        "trip-001",
                        "Passport",
                        0,
                        false
                )
        );
    }

    @Test
    void testMissingTripId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PackingItem(
                        "item-001",
                        "",
                        "Passport",
                        1,
                        false
                )
        );
    }

    @Test
    void testTrimItemName() {

        PackingItem item = new PackingItem(
                "item-001",
                "trip-001",
                "  Passport  ",
                1,
                false
        );

        assertEquals("Passport", item.getName());
    }
}
