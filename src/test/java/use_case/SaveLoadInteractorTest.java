package use_case;

import data_access.JsonGameSaveDataAccessObject;
import data_access.JsonStoryTemplateDataAccessObject;
import entity.Game;
import entity.state.GameSnapshot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.MovementFixtures;

import static org.junit.jupiter.api.Assertions.*;

class SaveLoadInteractorTest {
    @TempDir Path directory;
    private final StoryTemplateDataAccessInterface templates = new JsonStoryTemplateDataAccessObject();
    private final GameFactory factory = new GameFactory(new Random(42));
    private final GameOutputAssembler assembler = new GameOutputAssembler();
    private final List<GameOutputData> outputs = new ArrayList<>();

    @ParameterizedTest
    @CsvSource({"true, door", "true, trivia", "false, door", "false, trivia"})
    void saveThenLoadResumesAfterEitherFirstGate(boolean loadFromMenu, String firstGate) {
        Path file = directory.resolve("save.json");
        GameContext source = new GameContext();
        SaveGameInputBoundary save = new SaveGameInteractor(source, new JsonGameSaveDataAccessObject(file),
                assembler, outputs::add);
        Game original = factory.create(templates.load("laboratory"));
        source.replace(original);
        completeFirstLoungeGate(original, firstGate);
        GameSnapshot expected = original.snapshot();
        save.save();
        assertEquals(1, outputs.size());
        assertEquals("Game saved.", outputs.get(0).message());
        assertSame(original, source.requireCurrent());
        assertEquals(expected, original.snapshot());

        GameContext destination = loadFromMenu ? new GameContext() : source;
        String remainingGate = firstGate.equals("door") ? "trivia" : "door";
        passLoungeGate(original, remainingGate);
        assertTrue(original.move().changed());
        LoadGameInputBoundary load = new LoadGameInteractor(destination, new JsonGameSaveDataAccessObject(file),
                templates, new GameFactory(new Random(91)), assembler, data -> {
                    assertNotSame(original, destination.requireCurrent());
                    assertEquals(expected, destination.requireCurrent().snapshot());
                    outputs.add(data);
                });
        load.load();
        assertEquals(2, outputs.size());
        GameOutputData loaded = outputs.get(1);
        assertEquals("Game loaded.", loaded.message());
        assertEquals(Optional.of("lounge"), loaded.roomId());
        assertEquals(List.of("key", "wristband"), loaded.inventory().stream()
                .map(ItemData::collectableId).sorted().collect(Collectors.toList()));
        assertFalse(loaded.canMove());
        Game resumed = destination.requireCurrent();
        passLoungeGate(resumed, remainingGate);
        assertTrue(resumed.move().changed());
        assertEquals("records", resumed.currentRoomId());
    }

    private static void completeFirstLoungeGate(Game game, String gate) {
        assertTrue(game.interact("lamp", "switch-on", Optional.empty()).changed());
        assertTrue(game.interact("sofa", "lift-lit", Optional.empty()).changed());
        passLoungeGate(game, gate);
    }

    private static void passLoungeGate(Game game, String gate) {
        if (gate.equals("door")) {
            assertTrue(game.useItems("lounge-door").changed());
        } else {
            assertTrue(game.submitAnswer("lounge-question", game.generatedValues().get("code")).changed());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing", "corrupt", "unknown template", "incompatible version",
            "door only", "trivia only"})
    void failedLoadPreservesTheMenuOrExistingSession(String failure) throws IOException {
        Path file = directory.resolve("slot.json");
        GameSaveDataAccessInterface saves = new JsonGameSaveDataAccessObject(file);
        Game playing = factory.create(templates.load("laboratory"));
        GameSnapshot original = playing.snapshot();
        String expectedMessage;
        switch (failure) {
            case "missing":
                expectedMessage = "No saved game";
                break;
            case "corrupt":
                Files.writeString(file, "{");
                expectedMessage = "Could not read";
                break;
            case "unknown template":
                saves.save(MovementFixtures.twoRoomGame().snapshot());
                expectedMessage = "Unknown story";
                break;
            case "incompatible version":
                saves.save(new GameSnapshot(original.schemaVersion(), original.templateId(), original.templateVersion() + 1,
                        original.currentRoomId(), original.status(), original.generatedValues(),
                        original.items(), original.objects(), original.locks()));
                expectedMessage = "does not match";
                break;
            case "door only":
            case "trivia only":
                Game incomplete = factory.create(templates.load("laboratory"));
                completeFirstLoungeGate(incomplete, failure.equals("door only") ? "door" : "trivia");
                GameSnapshot partial = incomplete.snapshot();
                saves.save(new GameSnapshot(partial.schemaVersion(), partial.templateId(), partial.templateVersion(),
                        "records", partial.status(), partial.generatedValues(), partial.items(), partial.objects(),
                        partial.locks()));
                expectedMessage = "Incomplete gates in preceding room: lounge";
                break;
            default: throw new AssertionError(failure);
        }
        for (GameContext context : List.of(new GameContext(), new GameContext(playing))) {
            Optional<Game> before = context.current();
            outputs.clear();
            new LoadGameInteractor(context, saves, templates, factory, assembler, outputs::add).load();
            assertEquals(before, context.current());
            assertEquals(original, playing.snapshot());
            assertEquals(1, outputs.size());
            assertTrue(outputs.get(0).message().contains(expectedMessage));
            assertEquals(before.map(Game::currentRoomId), outputs.get(0).roomId());
        }
    }

    @Test
    void saveFromMenuGivesFeedbackAndLeavesTheSlotEmpty() {
        Path file = directory.resolve("save.json");
        new SaveGameInteractor(new GameContext(), new JsonGameSaveDataAccessObject(file), assembler, outputs::add).save();
        assertEquals(1, outputs.size());
        assertEquals("Start or load a game before saving.", outputs.get(0).message());
        assertTrue(outputs.get(0).roomId().isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void writeFailureReportsTheErrorAndPreservesTheCurrentGame() throws IOException {
        Path nonDirectory = Files.createFile(directory.resolve("regular-file"));
        Game game = MovementFixtures.twoRoomGame();
        GameSnapshot before = game.snapshot();
        GameContext context = new GameContext(game);
        new SaveGameInteractor(context, new JsonGameSaveDataAccessObject(nonDirectory.resolve("slot.json")),
                assembler, outputs::add).save();
        assertEquals(1, outputs.size());
        assertTrue(outputs.get(0).message().contains("Save failed"));
        assertEquals(Optional.of(game.currentRoomId()), outputs.get(0).roomId());
        assertSame(game, context.requireCurrent());
        assertEquals(before, game.snapshot());
    }

    @Test
    void anEscapedGameCanStillBeSaved() {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        game.move();
        MovementFixtures.completeGates(game);
        game.move();
        GameSaveDataAccessInterface saves = new JsonGameSaveDataAccessObject(directory.resolve("save.json"));
        new SaveGameInteractor(new GameContext(game), saves, assembler, outputs::add).save();
        assertEquals(game.snapshot(), saves.load().orElseThrow());
        assertTrue(outputs.get(0).escaped());
        assertEquals("Game saved.", outputs.get(0).message());
    }
}
