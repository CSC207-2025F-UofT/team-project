package entity;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @Test
    void possessionUsesExactIdsAndRequiresEveryRequestedItem() {
        Inventory inventory = new Inventory();
        Collectable key = new Collectable("key", "Key", "A key.", true);
        inventory.add(key);
        inventory.add(new Collectable("note", "Key", "Same name, different item.", true));
        assertSame(key, inventory.require("key"));
        assertTrue(inventory.containsAll(Set.of("key", "note")));
        assertFalse(inventory.containsAll(Set.of("key", "badge")));
        assertFalse(inventory.contains("Key"));
        assertFalse(inventory.contains("badge"));
        DomainException missing = assertThrows(DomainException.class, () -> inventory.require("badge"));
        assertEquals(ResultCode.MISSING_ITEM, missing.code());
    }

    @Test
    void duplicateIdCannotReplaceTheOriginalPhysicalItem() {
        Inventory inventory = new Inventory();
        Collectable original = new Collectable("key", "Original", "Original key.", true);
        inventory.add(original);
        DomainException duplicate = assertThrows(DomainException.class, () ->
                inventory.add(new Collectable("key", "Copy", "Copied key.", true)));
        assertEquals(ResultCode.INVALID_ACQUISITION, duplicate.code());
        assertEquals(1, inventory.items().size());
        assertSame(original, inventory.require("key"));
    }

    @Test
    void itemAndIdQueriesAreImmutableDetachedCollections() {
        Inventory inventory = new Inventory();
        inventory.add(new Collectable("key", "Key", "A key.", true));
        List<Collectable> before = inventory.items();
        Set<String> idsBefore = inventory.itemIds();
        inventory.add(new Collectable("note", "Note", "A note.", true));
        assertEquals(1, before.size());
        assertEquals(Set.of("key"), idsBefore);
        assertThrows(UnsupportedOperationException.class, before::clear);
        assertThrows(UnsupportedOperationException.class, idsBefore::clear);
        assertEquals(2, inventory.items().size());
    }
}
