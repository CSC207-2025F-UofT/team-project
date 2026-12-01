package entity;

import entity.state.GameSnapshot;
import entity.state.ItemLocation;
import entity.state.ItemState;
import entity.state.LockState;
import entity.state.ObjectState;
import entity.state.TriviaState;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import support.GameFixtures;
import support.MovementFixtures;

import static org.junit.jupiter.api.Assertions.*;

class GameSnapshotCaptureTest {
    @Test
    void capturesUnvisitedRoomsAndBothGatesWithoutEnteringTheRooms() {
        Room first = MovementFixtures.room("first", Optional.of("vault"),
                Map.of("key", MovementFixtures.item("key", true)), Set.of("key"));
        Interactable panel = new Interactable("panel", "Vault panel", Map.of("off", "Dark display"),
                Map.of("mode", "off"), Map.of("mode", Set.of("off")), Map.of());
        Room vault = new Room("vault", "Vault", "The last room",
                new TriviaLock("quiz", "Question", "Correct", Optional.empty()),
                new ItemLock("door", "Vault door", "Open", Set.of("badge")), Optional.empty(),
                Map.of("panel", panel), Map.of("badge", MovementFixtures.item("badge", true),
                        "note", MovementFixtures.item("note", false)));
        Game game = new Game("Escape", "Find the exit", Map.of("first", first, "vault", vault),
                "first", "laboratory", 2, Map.of("pin", "007"));
        List<Collectable> inventoryBefore = game.inventoryItems();

        GameSnapshot saved = game.snapshot();

        assertEquals(4, saved.schemaVersion());
        assertEquals("laboratory", saved.templateId());
        assertEquals(2, saved.templateVersion());
        assertEquals("first", saved.currentRoomId());
        assertEquals(GameStatus.ACTIVE, saved.status());
        assertEquals(Map.of("pin", "007"), saved.generatedValues());
        assertEquals(Set.of(new ItemState("key", ItemLocation.INVENTORY, Optional.empty(), true),
                new ItemState("badge", ItemLocation.ROOM, Optional.of("vault"), true),
                new ItemState("note", ItemLocation.ROOM, Optional.of("vault"), false)), Set.copyOf(saved.items()));
        assertEquals(List.of(new ObjectState("panel", Map.of("mode", "off"), Set.of())), saved.objects());
        Optional<TriviaState> authored = Optional.of(new TriviaState("Enter the exit code.", List.of(), "PASS"));
        assertEquals(Set.of(new LockState("first-door", false, Optional.empty()),
                new LockState("first-question", false, authored), new LockState("door", false, Optional.empty()),
                new LockState("quiz", false, Optional.empty())), Set.copyOf(saved.locks()));
        assertEquals(inventoryBefore, game.inventoryItems());
        assertEquals("first", game.currentRoomId());
        assertFalse(vault.findCollectable("note").orElseThrow().isRevealed());
        assertEquals(saved, game.snapshot());

        MovementFixtures.completeGates(game);
        assertTrue(game.move().changed());
        GameSnapshot later = game.snapshot();
        assertEquals("vault", later.currentRoomId());
        assertTrue(later.items().contains(new ItemState("badge", ItemLocation.INVENTORY, Optional.empty(), true)));
        assertTrue(later.locks().contains(new LockState("first-door", true, Optional.empty())));
        assertTrue(later.locks().contains(new LockState("first-question", true, authored)));
        assertTrue(saved.items().contains(new ItemState("badge", ItemLocation.ROOM, Optional.of("vault"), true)));
    }

    @Test
    void keepsCompletedActionsAndItemsWhenCapturingAnEscapedGame() {
        Game game = GameFixtures.drawerGame();
        GameSnapshot beforeOpening = game.snapshot();
        assertTrue(game.interact("drawer", "open", Optional.empty()).changed());
        assertTrue(game.useItems("door").changed());
        Optional<TriviaState> question = Optional.of(new TriviaState("What three-digit code is on the desk?",
                List.of(), "007"));
        assertEquals(Set.of(new LockState("door", true, Optional.empty()), new LockState("question", false, question)),
                Set.copyOf(game.snapshot().locks()));
        assertTrue(game.submitAnswer("question", "007").changed());
        assertTrue(game.move().changed());

        GameSnapshot escaped = game.snapshot();
        assertEquals(GameStatus.ESCAPED, escaped.status());
        assertEquals("lab", escaped.currentRoomId());
        assertEquals(List.of(new ObjectState("drawer", Map.of("mode", "open"), Set.of("open"))), escaped.objects());
        assertEquals(List.of(new ItemState("card", ItemLocation.INVENTORY, Optional.empty(), true)), escaped.items());
        assertEquals(Set.of(new LockState("door", true, Optional.empty()), new LockState("question", true, question)),
                Set.copyOf(escaped.locks()));
        assertEquals(List.of(new ObjectState("drawer", Map.of("mode", "closed"), Set.of())), beforeOpening.objects());
        assertEquals(List.of(new ItemState("card", ItemLocation.ROOM, Optional.of("lab"), false)), beforeOpening.items());
    }

    @Test
    void preservesTheCachedApiQuestionBeforeAndAfterAnswering() {
        Room room = new Room("lab", "Lab", "A puzzle",
                new TriviaLock("quiz", "Exit question", "Passed", Optional.empty()),
                new ItemLock("door", "Door", "Opened", Set.of("key")), Optional.empty(), Map.of(),
                Map.of("key", MovementFixtures.item("key", true)));
        Game game = MovementFixtures.game(room);
        List<String> choices = List.of("210", "021");
        game.installTrivia("quiz", new Trivia("Enter the code.", choices, "021"));
        Optional<TriviaState> question = Optional.of(new TriviaState("Enter the code.", choices, "021"));
        GameSnapshot awaitingAnswer = game.snapshot();
        assertTrue(game.submitAnswer("quiz", "021").changed());

        LockState lockedDoor = new LockState("door", false, Optional.empty());
        assertEquals(Set.of(lockedDoor, new LockState("quiz", false, question)), Set.copyOf(awaitingAnswer.locks()));
        assertEquals(Set.of(lockedDoor, new LockState("quiz", true, question)), Set.copyOf(game.snapshot().locks()));
    }
}
