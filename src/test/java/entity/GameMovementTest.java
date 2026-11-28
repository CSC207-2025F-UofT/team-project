package entity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.MovementFixtures;
import static org.junit.jupiter.api.Assertions.*;

class GameMovementTest {
    @Test
    void startingEntryTransfersOriginalVisibleItemAndLeavesFutureAndHiddenItemsAlone() {
        Collectable key = MovementFixtures.item("key", true);
        Collectable hidden = MovementFixtures.item("hidden", false);
        Collectable laterKey = MovementFixtures.item("later-key", true);
        Room first = MovementFixtures.room("first", Optional.of("second"),
                Map.of("key", key, "hidden", hidden), Set.of("key"));
        Room second = MovementFixtures.room("second", Optional.empty(),
                Map.of("later-key", laterKey), Set.of("later-key"));

        Game game = MovementFixtures.game(first, second);

        assertEquals("first", game.currentRoomId());
        assertEquals(1, game.inventoryItems().size());
        assertSame(key, game.inventoryItems().get(0));
        assertTrue(first.findCollectable("key").isEmpty());
        assertSame(hidden, first.findCollectable("hidden").orElseThrow());
        assertFalse(hidden.isRevealed());
        assertSame(laterKey, second.findCollectable("later-key").orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"false,false,DOOR_LOCKED", "true,false,TRIVIA_LOCKED", "false,true,DOOR_LOCKED"})
    void eitherIncompleteGateBlocksDepartureWithoutChangingAnyLocation(
            boolean doorDone, boolean questionDone, ResultCode expectedCode) {
        Game game = MovementFixtures.twoRoomGame();
        Room first = game.currentRoom();
        Room second = game.rooms().get(1);
        List<Collectable> inventoryBefore = game.inventoryItems();
        List<Collectable> futureBefore = second.allCollectables();
        if (doorDone) game.useItems("first-door");
        if (questionDone) game.submitAnswer("first-question", "PASS");

        assertFalse(game.canMove());
        DomainResult result = game.move();

        assertEquals(expectedCode, result.code());
        assertFalse(result.changed());
        assertSame(first, game.currentRoom());
        assertEquals(GameStatus.ACTIVE, game.status());
        assertEquals(inventoryBefore, game.inventoryItems());
        assertEquals(futureBefore, second.allCollectables());
        assertFalse(result.resultText().contains("Obtained:"));
    }

    @Test
    void successfulMoveCollectsOnlyDestinationVisibleItemsAndPreservesEarlierItems() {
        Game game = MovementFixtures.twoRoomGame();
        Collectable oldKey = game.inventoryItems().get(0);
        Room second = game.rooms().get(1);
        Collectable nextKey = second.findCollectable("second-key").orElseThrow();
        Collectable hidden = second.findCollectable("hidden").orElseThrow();
        MovementFixtures.completeGates(game);
        assertTrue(game.canMove());

        DomainResult result = game.move();

        assertEquals(ResultCode.SUCCESS, result.code());
        assertTrue(result.changed());
        assertSame(second, game.currentRoom());
        assertEquals(GameStatus.ACTIVE, game.status());
        assertEquals(2, game.inventoryItems().size());
        assertSame(oldKey, game.inventoryItems().get(0));
        assertSame(nextKey, game.inventoryItems().get(1));
        assertEquals(List.of(hidden), second.allCollectables());
        assertFalse(hidden.isRevealed());
        assertTrue(result.resultText().contains("Obtained: second-key label."));
        assertFalse(result.resultText().contains("first-key label"));
        assertFalse(game.canMove(), "The new room has its own incomplete gates");
        assertUniqueLocations(game);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void finalRoomRequiresBothGatesInEitherOrderBeforeEscaping(boolean doorFirst) {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        game.move();
        assertTrue(game.currentRoom().isFinal());
        if (doorFirst) game.useItems("second-door");
        else game.submitAnswer("second-question", "PASS");
        assertFalse(game.canMove());
        assertFalse(game.move().changed());
        assertEquals(GameStatus.ACTIVE, game.status());
        if (doorFirst) game.submitAnswer("second-question", "PASS");
        else game.useItems("second-door");

        assertTrue(game.canMove());
        assertTrue(game.move().changed());
        assertEquals(GameStatus.ESCAPED, game.status());
        List<Collectable> inventory = game.inventoryItems();
        assertFalse(game.canMove());
        assertEquals(ResultCode.GAME_ESCAPED, game.move().code());
        assertEquals(ResultCode.GAME_ESCAPED, game.useItems("second-door").code());
        assertEquals(ResultCode.GAME_ESCAPED, game.submitAnswer("second-question", "PASS").code());
        assertEquals(inventory, game.inventoryItems());
        assertUniqueLocations(game);
    }

    @Test
    void queriesAndReturnedCollectionsCannotAcquireFutureOrHiddenItems() {
        Game game = MovementFixtures.twoRoomGame();
        Room later = game.rooms().get(1);
        List<Collectable> held = game.inventoryItems();
        List<Collectable> remaining = later.allCollectables();
        for (int attempt = 0; attempt < 3; attempt++) {
            game.canMove();
            game.currentRoomId();
            game.rooms();
            game.itemDetails(Set.of("first-key", "second-key", "hidden"));
            later.visibleCollectables();
            later.findCollectable("hidden");
        }
        assertEquals(held, game.inventoryItems());
        assertEquals(remaining, later.allCollectables());
        assertFalse(later.findCollectable("hidden").orElseThrow().isRevealed());
        assertThrows(UnsupportedOperationException.class, () -> game.rooms().clear());
        assertThrows(UnsupportedOperationException.class, () -> later.allCollectables().clear());
        assertThrows(UnsupportedOperationException.class, () -> later.visibleCollectables().clear());
        assertThrows(UnsupportedOperationException.class, () -> game.itemDetails(Set.of("hidden")).clear());
        assertUniqueLocations(game);
    }

    @Test
    void invalidSuccessorFailsBeforeStartingRoomItemsCanBeTransferred() {
        Collectable key = MovementFixtures.item("key", true);
        Room first = MovementFixtures.room("first", Optional.of("missing"),
                Map.of("key", key), Set.of("key"));

        assertThrows(IllegalArgumentException.class, () -> MovementFixtures.game(first));

        assertSame(key, first.findCollectable("key").orElseThrow());
        assertEquals(List.of(key), first.visibleCollectables());
    }

    @Test
    void duplicateItemLocationsAreRejectedBeforeAnyAcquisition() {
        Collectable key = MovementFixtures.item("key", true);
        Room first = MovementFixtures.room("first", Optional.of("second"),
                Map.of("key", key), Set.of("key"));
        Room second = MovementFixtures.room("second", Optional.empty(),
                Map.of("key", MovementFixtures.item("key", true)), Set.of("key"));

        assertThrows(IllegalArgumentException.class, () -> MovementFixtures.game(first, second));
        assertSame(key, first.findCollectable("key").orElseThrow());
        assertEquals(1, second.allCollectables().size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void failedDestinationPreflightLeavesCurrentRoomAndAllItemLocationsUnchanged() throws Exception {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        Room before = game.currentRoom();
        Room destination = game.rooms().get(1);
        // Simulate corrupted room storage to reach a defensive failure that valid
        // constructors prevent. No production API permits this malformed index.
        java.lang.reflect.Field field = Room.class.getDeclaredField("collectables");
        field.setAccessible(true);
        Map<String, Collectable> storage = (Map<String, Collectable>) field.get(destination);
        Map<String, Collectable> corrupted = new java.util.LinkedHashMap<>();
        Collectable valid = destination.findCollectable("second-key").orElseThrow();
        corrupted.put(valid.id(), valid);
        corrupted.put("wrong-index", MovementFixtures.item("missing-index", true));
        corrupted.putAll(storage);
        storage.clear();
        storage.putAll(corrupted);
        List<Collectable> inventoryBefore = game.inventoryItems();
        List<Collectable> roomBefore = destination.allCollectables();

        DomainResult result = game.move();

        assertEquals(ResultCode.INVALID_ACQUISITION, result.code());
        assertFalse(result.changed());
        assertSame(before, game.currentRoom());
        assertEquals(GameStatus.ACTIVE, game.status());
        assertEquals(inventoryBefore, game.inventoryItems());
        assertEquals(roomBefore, destination.allCollectables());
        assertSame(valid, destination.findCollectable("second-key").orElseThrow());
        assertFalse(result.resultText().contains("Obtained:"));
    }

    private static void assertUniqueLocations(Game game) {
        Set<String> seen = new java.util.HashSet<>();
        for (Collectable held : game.inventoryItems()) assertTrue(seen.add(held.id()));
        for (Room room : game.rooms()) {
            for (Collectable item : room.allCollectables()) assertTrue(seen.add(item.id()));
        }
        assertEquals(Set.of("first-key", "second-key", "hidden"), seen);
    }
}
