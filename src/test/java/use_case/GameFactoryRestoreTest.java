package use_case;

import data_access.JsonGameSaveDataAccessObject;
import data_access.JsonStoryTemplateDataAccessObject;
import entity.*;
import entity.state.*;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class GameFactoryRestoreTest {
    private final StoryTemplate story = new JsonStoryTemplateDataAccessObject().load("laboratory");
    private final GameFactory newGame = new GameFactory(new Random(11));
    private final GameFactory restore = new GameFactory(new Random() {
        @Override protected int next(int bits) { throw new AssertionError("Restore used randomness"); }
    });

    @Test
    void restoresThroughDiskAndResumesIndependentlyInEitherGateOrder(@TempDir Path directory) {
        Game original = newGame.create(story);
        String code = original.generatedValues().get("code");
        collectLoungeKey(original);
        assertTrue(original.useItems("lounge-door").changed());
        JsonGameSaveDataAccessObject slot = new JsonGameSaveDataAccessObject(directory.resolve("save.json"));
        slot.save(original.snapshot());

        Game loaded = restore.restore(story, slot.load().orElseThrow());
        assertEquals(original.snapshot(), loaded.snapshot());
        assertNotSame(original.currentRoom(), loaded.currentRoom());
        assertNotSame(original.inventoryItems().get(0), loaded.inventoryItems().get(0));
        assertTrue(loaded.currentRoom().findInteractable("lamp").orElseThrow().isActionCompleted("switch-on"));
        assertFalse(loaded.interact("lamp", "switch-on", Optional.empty()).changed());
        assertTrue(loaded.submitAnswer("lounge-question", code).changed());
        assertTrue(loaded.move().changed());
        assertEquals("lounge", original.currentRoomId());
        assertFalse(original.currentRoom().exitChallenge().isUnlocked());

        assertTrue(loaded.submitAnswer("records-question", "EAST").changed());
        Game second = restore.restore(story, loaded.snapshot());
        assertEquals(loaded.snapshot(), second.snapshot());
        assertTrue(second.currentRoom().exitChallenge().isUnlocked());
        assertFalse(second.currentRoom().doorLock().isUnlocked());
        assertTrue(second.interact("cabinet", "unlock", Optional.of("key")).changed());
        assertTrue(second.useItems("records-door").changed());
        assertTrue(second.move().changed());
        assertTrue(second.interact("press", "insert", Optional.of("card")).changed());
        assertTrue(second.interact("press", "stamp", Optional.empty()).changed());
        assertTrue(second.submitAnswer("platform-question", "DAWN").changed());
        assertTrue(second.useItems("platform-door").changed());
        assertTrue(second.move().changed());
        Game escaped = restore.restore(story, second.snapshot());
        assertEquals(GameStatus.ESCAPED, escaped.status());
        assertEquals(second.snapshot(), escaped.snapshot());
    }

    @Test
    void usesExactSavedItemLocationsWithoutEnteringTheRoom() {
        EditedSave save = new EditedSave(newGame.create(story).snapshot());
        save.items.replaceAll(item -> item.collectableId().equals("wristband")
                ? new ItemState("wristband", ItemLocation.ROOM, Optional.of("lounge"), true) : item);
        Game loaded = restore.restore(story, save.snapshot());
        assertTrue(loaded.inventoryItems().isEmpty());
        assertTrue(loaded.currentRoom().findCollectable("wristband").orElseThrow().isRevealed());
    }

    @Test
    void retainsUninitializedAndCachedApiQuestions() {
        RoomDefinition first = story.rooms.get(0);
        TriviaLockDefinition api = new TriviaLockDefinition(first.exitChallenge.id, "Question", "Passed",
                new TriviaSpec(TriviaSource.API, Optional.empty(), Optional.empty()), Optional.empty());
        List<RoomDefinition> rooms = new ArrayList<>(story.rooms);
        rooms.set(0, new RoomDefinition(first.id, first.name, first.description, first.interactables,
                first.nextRoomId, first.doorLock, api));
        StoryTemplate template = new StoryTemplate(story.id, story.version, story.title, story.background,
                rooms, story.items, story.startingRoomId, Map.of("code", new RandomizationRule(7, 8, 4)));
        Game original = newGame.create(template);
        assertEquals("0007", original.generatedValues().get("code"));
        Game pending = restore.restore(template, original.snapshot());
        assertTrue(pending.triviaFor(api.id).isEmpty());
        EditedSave invalid = new EditedSave(pending.snapshot());
        invalid.setGate(api.id, true, Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> restore.restore(template, invalid.snapshot()));

        pending.installTrivia(api.id, new Trivia("Which code?", List.of("021", "210"), "021"));
        Game cached = restore.restore(template, pending.snapshot());
        assertEquals(pending.snapshot(), cached.snapshot());
        assertTrue(cached.submitAnswer(api.id, "021").changed());
        assertEquals(cached.snapshot(), restore.restore(template, cached.snapshot()).snapshot());
        assertTrue(original.triviaFor(api.id).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"template ID", "template version", "missing value", "extra value", "bad width",
            "out of range", "missing item", "extra item", "wrong owner", "missing object", "extra object",
            "state key", "state value", "unknown action", "repeatable action", "missing gate", "extra gate",
            "door question", "door without items", "missing authored question", "changed question",
            "unknown room", "skipped gates", "escaped early", "escaped behind final gate"})
    void rejectsIncompatibleSaves(String defect) {
        Game original = newGame.create(story);
        EditedSave save = new EditedSave(original.snapshot());
        switch (defect) {
            case "template ID": save.templateId = "other"; break;
            case "template version": save.templateVersion++; break;
            case "missing value": save.values.clear(); break;
            case "extra value": save.values.put("extra", "42"); break;
            case "bad width": save.values.put("code", "7"); break;
            case "out of range": save.values.put("code", "10000"); break;
            case "missing item": save.items.remove(0); break;
            case "extra item": save.items.add(new ItemState("bonus", ItemLocation.INVENTORY, Optional.empty(), true)); break;
            case "wrong owner":
                save.items.replaceAll(item -> item.collectableId().equals("key")
                        ? new ItemState("key", ItemLocation.ROOM, Optional.of("records"), false) : item);
                break;
            case "missing object": save.objects.remove(0); break;
            case "extra object": save.objects.add(new ObjectState("extra", Map.of(), Set.of())); break;
            case "state key": save.setObject("lamp", Map.of("typo", "off"), Set.of()); break;
            case "state value": save.setObject("lamp", Map.of("mode", "purple"), Set.of()); break;
            case "unknown action": save.setObject("lamp", Map.of("mode", "off"), Set.of("missing")); break;
            case "repeatable action": save.setObject("bell", Map.of("mode", "ready"), Set.of("ring")); break;
            case "missing gate": save.locks.remove(0); break;
            case "extra gate": save.locks.add(new LockState("extra", false, Optional.empty())); break;
            case "door question": save.setGate("lounge-door", false, Optional.of(new TriviaState("?", List.of(), "A"))); break;
            case "door without items": save.setGate("lounge-door", true, Optional.empty()); break;
            case "missing authored question": save.setGate("lounge-question", false, Optional.empty()); break;
            case "changed question": save.setGate("lounge-question", false, Optional.of(new TriviaState("?", List.of(), "A"))); break;
            case "unknown room": save.roomId = "missing"; break;
            case "skipped gates": save.roomId = "records"; break;
            case "escaped early":
                collectLoungeKey(original);
                original.useItems("lounge-door");
                original.submitAnswer("lounge-question", original.generatedValues().get("code"));
                save = new EditedSave(original.snapshot());
                save.status = GameStatus.ESCAPED;
                break;
            case "escaped behind final gate":
                save.items.replaceAll(item -> new ItemState(item.collectableId(), ItemLocation.INVENTORY, Optional.empty(), true));
                save.locks.replaceAll(lock -> new LockState(lock.lockId(), !lock.lockId().equals("platform-door"), lock.trivia()));
                save.roomId = "platform";
                save.status = GameStatus.ESCAPED;
                break;
            default: fail(defect);
        }
        GameSnapshot invalid = save.snapshot();
        assertThrows(IllegalArgumentException.class, () -> restore.restore(story, invalid));
    }

    private static void collectLoungeKey(Game game) {
        assertTrue(game.interact("lamp", "switch-on", Optional.empty()).changed());
        assertTrue(game.interact("sofa", "lift-lit", Optional.empty()).changed());
    }

    private static final class EditedSave {
        String templateId;
        int templateVersion;
        String roomId;
        GameStatus status;
        final Map<String, String> values;
        final List<ItemState> items;
        final List<ObjectState> objects;
        final List<LockState> locks;

        EditedSave(GameSnapshot saved) {
            templateId = saved.templateId();
            templateVersion = saved.templateVersion();
            roomId = saved.currentRoomId();
            status = saved.status();
            values = new HashMap<>(saved.generatedValues());
            items = new ArrayList<>(saved.items());
            objects = new ArrayList<>(saved.objects());
            locks = new ArrayList<>(saved.locks());
        }

        void setGate(String id, boolean unlocked, Optional<TriviaState> question) {
            locks.replaceAll(lock -> lock.lockId().equals(id) ? new LockState(id, unlocked, question) : lock);
        }

        void setObject(String id, Map<String, String> state, Set<String> completed) {
            objects.replaceAll(object -> object.id().equals(id) ? new ObjectState(id, state, completed) : object);
        }

        GameSnapshot snapshot() {
            return new GameSnapshot(4, templateId, templateVersion, roomId, status, values, items, objects, locks);
        }
    }
}
