package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ItemLockTest {

    private Inventory inventory;
    private ItemLock lock;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();

        // Start with one of the two required items.
        inventory.add(new Collectable(
                "key", "Key", "Test key.", true));

        lock = new ItemLock(
                "door",
                "Test door",
                "Open!",
                Set.of("key", "card"));
    }

    @Test
    void testMissingItem() {
        DomainResult result = lock.tryUnlock(inventory);

        // Having only the key should not unlock the door.
        assertEquals(ResultCode.MISSING_ITEM, result.code());
        assertFalse(result.changed());
        assertFalse(lock.isUnlocked());
        assertEquals(1, inventory.items().size());
    }

    @Test
    void testWrongItem() {
        inventory.add(new Collectable(
                "wrong-card", "Card", "A different card.", true));

        DomainResult result = lock.tryUnlock(inventory);

        assertEquals(ResultCode.MISSING_ITEM, result.code());
        assertFalse(result.changed());
        assertFalse(lock.isUnlocked());
        assertEquals(2, inventory.items().size());
    }

    @Test
    void testUnlockTwice() {
        inventory.add(new Collectable(
                "card", "Card", "Test card.", true));

        List<Collectable> before = inventory.items();

        // Both required items should unlock the door.
        DomainResult first = lock.tryUnlock(inventory);

        assertEquals(ResultCode.SUCCESS, first.code());
        assertTrue(first.changed());
        assertTrue(lock.isUnlocked());
        assertEquals(before, inventory.items());

        // Unlocking again should leave everything unchanged.
        DomainResult second = lock.tryUnlock(inventory);

        assertEquals(ResultCode.ALREADY_UNLOCKED, second.code());
        assertFalse(second.changed());
        assertTrue(lock.isUnlocked());
        assertEquals(before, inventory.items());
    }
}