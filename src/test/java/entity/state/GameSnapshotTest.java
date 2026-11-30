package entity.state;

import entity.GameStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameSnapshotTest {
    @Test
    void retainsDetachedStateForTheEntireGame() {
        ItemState held = new ItemState("key", ItemLocation.INVENTORY, Optional.empty(), true);
        ItemState hidden = new ItemState("badge", ItemLocation.ROOM, Optional.of("vault"), false);
        ObjectState panel = new ObjectState("panel", Map.of("mode", "open"), Set.of("release"));
        TriviaState question = new TriviaState("Code?", List.of(), "007");
        LockState quiz = new LockState("quiz", false, Optional.of(question));
        Map<String, String> generated = new HashMap<>(Map.of("pin", "007"));
        List<ItemState> items = new ArrayList<>(List.of(held, hidden));
        List<ObjectState> objects = new ArrayList<>(List.of(panel));
        List<LockState> locks = new ArrayList<>(List.of(quiz));

        GameSnapshot saved = new GameSnapshot(4, "laboratory", 2, "hall", GameStatus.ACTIVE,
                generated, items, objects, locks);
        generated.clear();
        items.clear();
        objects.clear();
        locks.clear();

        assertEquals(4, saved.schemaVersion());
        assertEquals("laboratory", saved.templateId());
        assertEquals(2, saved.templateVersion());
        assertEquals("hall", saved.currentRoomId());
        assertEquals(GameStatus.ACTIVE, saved.status());
        assertEquals(Map.of("pin", "007"), saved.generatedValues());
        assertEquals(List.of(held, hidden), saved.items());
        assertEquals(List.of(panel), saved.objects());
        assertEquals(List.of(quiz), saved.locks());
        assertThrows(UnsupportedOperationException.class, saved.generatedValues()::clear);
        assertThrows(UnsupportedOperationException.class, saved.items()::clear);
        assertThrows(UnsupportedOperationException.class, saved.objects()::clear);
        assertThrows(UnsupportedOperationException.class, saved.locks()::clear);
    }

    @Test
    void roomItemsCanBeHiddenOrVisibleBeforeAcquisition() {
        ItemState hidden = new ItemState("badge", ItemLocation.ROOM, Optional.of("vault"), false);
        ItemState visible = new ItemState("badge", ItemLocation.ROOM, Optional.of("vault"), true);
        assertEquals("badge", hidden.collectableId());
        assertEquals(ItemLocation.ROOM, hidden.location());
        assertEquals(Optional.of("vault"), hidden.roomId());
        assertFalse(hidden.revealed());
        assertTrue(visible.revealed());
        assertNotEquals(hidden, visible);
    }

    @Test
    void rejectsContradictoryItemLocations() {
        assertThrows(IllegalArgumentException.class,
                () -> new ItemState("key", ItemLocation.ROOM, Optional.empty(), false));
        assertThrows(IllegalArgumentException.class,
                () -> new ItemState("key", ItemLocation.ROOM, Optional.of(" "), true));
        assertThrows(IllegalArgumentException.class,
                () -> new ItemState("key", ItemLocation.INVENTORY, Optional.of("lab"), true));
        assertThrows(IllegalArgumentException.class,
                () -> new ItemState("key", ItemLocation.INVENTORY, Optional.empty(), false));
    }

    @Test
    void rejectsEarlierAndLaterSchemaVersions() {
        for (int version : List.of(3, 5)) {
            assertThrows(IllegalArgumentException.class, () -> new GameSnapshot(version, "lab", 1,
                    "hall", GameStatus.ACTIVE, Map.of(), List.of(), List.of(), List.of()));
        }
    }

    @Test
    void rejectsDuplicatedEntityIds() {
        ItemState held = new ItemState("key", ItemLocation.INVENTORY, Optional.empty(), true);
        ItemState inRoom = new ItemState("key", ItemLocation.ROOM, Optional.of("hall"), true);
        assertThrows(IllegalArgumentException.class, () -> new GameSnapshot(4, "lab", 1, "hall",
                GameStatus.ACTIVE, Map.of(), List.of(held, inRoom), List.of(), List.of()));

        ObjectState object = new ObjectState("key", Map.of(), Set.of());
        assertThrows(IllegalArgumentException.class, () -> new GameSnapshot(4, "lab", 1, "hall",
                GameStatus.ACTIVE, Map.of(), List.of(held), List.of(object), List.of()));
    }
}
