package use_case;

import entity.Action;
import entity.Collectable;
import entity.Game;
import entity.Interactable;
import entity.ItemLock;
import entity.Room;
import entity.Trivia;
import entity.TriviaLock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import support.MovementFixtures;
import static org.junit.jupiter.api.Assertions.*;

class Package2OutputTest {
    private final GameOutputAssembler assembler = new GameOutputAssembler();

    @Test
    void allRequiredLabelsAndOnlyHeldRequiredIdsAreRefreshedAfterAcquisition() {
        Action reveal = new Action("search", "Search", Optional.empty(), Set.of("badge"),
                "A badge appears.", false, List.of(), List.of());
        Interactable desk = new Interactable("desk", "Desk", Map.of("closed", "A desk."),
                Map.of("mode", "closed"), Map.of("mode", Set.of("closed")), Map.of("search", reveal));
        Room room = new Room("lab", "Lab", "Laboratory.",
                new TriviaLock("question", "Question", "Passed.",
                        Optional.of(new Trivia("Exit code?", List.of(), "PRIVATE-ANSWER"))),
                new ItemLock("door", "Door", "Opened.", Set.of("key", "badge")), Optional.empty(),
                Map.of("desk", desk), Map.of(
                        "key", new Collectable("key", "Brass key", "Key.", true),
                        "badge", new Collectable("badge", "Security badge", "Badge.", false),
                        "note", new Collectable("note", "Note", "Unrelated item.", true)));
        Game game = MovementFixtures.game(room);

        GameOutputData before = assembler.fromGame(game, "Before.", Optional.of("question"));
        LockData requirements = before.locks().get(0);
        assertEquals(Set.of("Brass key", "Security badge"), requirements.requiredItems().stream()
                .map(ItemData::label).collect(java.util.stream.Collectors.toSet()));
        assertEquals(Set.of("key"), requirements.heldRequiredIds());
        assertFalse(requirements.canUnlock());
        assertEquals("Exit code?", before.activeTrivia().orElseThrow().prompt());
        assertFalse(before.message().contains("PRIVATE-ANSWER"));
        assertFalse(before.narrative().contains("PRIVATE-ANSWER"));

        game.interact("desk", "search", Optional.empty());
        GameOutputData acquired = assembler.fromGame(game, "After.", Optional.empty());
        assertEquals(Set.of("key", "badge"), acquired.locks().get(0).heldRequiredIds());
        assertTrue(acquired.locks().get(0).canUnlock());
        assertTrue(acquired.actions().isEmpty());
        assertFalse(acquired.canMove());
        assertEquals(2, before.inventory().size(), "Older output is detached from later inventory");
        assertEquals(Set.of("key"), before.locks().get(0).heldRequiredIds());

        game.useItems("door");
        game.submitAnswer("question", "PRIVATE-ANSWER");
        GameOutputData ready = assembler.fromGame(game, "Ready.", Optional.empty());
        assertTrue(ready.canMove());
        assertTrue(ready.locks().stream().allMatch(LockData::unlocked));
        assertFalse(ready.locks().get(0).canUnlock());
    }

    @Test
    void outputCopiesEveryCallerOwnedCollectionAndNestedQuestionChoices() {
        List<ItemData> inventory = new ArrayList<>(List.of(new ItemData("key", "Key")));
        List<ActionData> actions = new ArrayList<>(List.of(new ActionData("desk", "read", "Read", false)));
        List<ItemData> required = new ArrayList<>(inventory);
        Set<String> held = new LinkedHashSet<>(Set.of("key"));
        LockData lock = new LockData("door", "lab", "Door", entity.LockKind.ITEM,
                false, required, held, true);
        List<LockData> locks = new ArrayList<>(List.of(lock));
        List<String> choices = new ArrayList<>(List.of("First", "Second"));
        TriviaData trivia = new TriviaData("question", "Which choice?", choices);
        List<StorySummary> stories = new ArrayList<>(List.of(new StorySummary("story", "Story", "Background")));
        Map<String, String> descriptions = new LinkedHashMap<>(Map.of("desk", "Desk description"));
        GameOutputData data = new GameOutputData(Optional.of("lab"), "Story", "Room text",
                descriptions, inventory, actions, locks, Optional.of(trivia), stories,
                "Current message", false, true, false);

        inventory.clear(); actions.clear(); required.clear(); held.clear(); locks.clear();
        choices.clear(); stories.clear(); descriptions.clear();

        assertEquals(1, data.inventory().size());
        assertEquals(1, data.actions().size());
        assertEquals("Desk description", data.objectDescriptions().get("desk"));
        assertEquals(1, data.locks().get(0).requiredItems().size());
        assertEquals(Set.of("key"), data.locks().get(0).heldRequiredIds());
        assertEquals(List.of("First", "Second"), data.activeTrivia().orElseThrow().choices());
        assertEquals(1, data.stories().size());
        assertThrows(UnsupportedOperationException.class, () -> data.inventory().clear());
        assertThrows(UnsupportedOperationException.class, () -> data.actions().clear());
        assertThrows(UnsupportedOperationException.class, () -> data.objectDescriptions().clear());
        assertThrows(UnsupportedOperationException.class, () -> data.locks().clear());
        assertThrows(UnsupportedOperationException.class, () -> lock.requiredItems().clear());
        assertThrows(UnsupportedOperationException.class, () -> lock.heldRequiredIds().clear());
        assertThrows(UnsupportedOperationException.class, () -> trivia.choices().clear());
        assertThrows(UnsupportedOperationException.class, () -> data.stories().clear());
    }

    @Test
    void menuAndNoGameNeverInheritRoomMovementOrQuestionState() {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        assertTrue(assembler.fromGame(game, "Ready.", Optional.of("first-question")).canMove());
        GameOutputData menu = assembler.fromStories(List.of(new StorySummary("story", "Story", "Background")), "Choose.");
        GameOutputData noGame = assembler.fromNoGame("No game.");
        for (GameOutputData data : List.of(menu, noGame)) {
            assertFalse(data.canMove());
            assertFalse(data.finalRoom());
            assertFalse(data.escaped());
            assertTrue(data.roomId().isEmpty());
            assertTrue(data.activeTrivia().isEmpty());
            assertTrue(data.inventory().isEmpty());
            assertTrue(data.locks().isEmpty());
        }
        assertEquals("Choose.", menu.message());
        assertEquals("No game.", noGame.message());
    }
}
