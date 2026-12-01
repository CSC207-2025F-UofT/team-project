package data_access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import entity.Game;
import entity.state.GameSnapshot;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.GameFixtures;
import use_case.DataAccessException;

import static org.junit.jupiter.api.Assertions.*;

class JsonGameSaveDataAccessObjectTest {
    @TempDir Path directory;
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void readsACompleteSaveAfterRestartAndReplacesTheSameSlot() throws IOException {
        Path file = directory.resolve("data/savegame.json");
        JsonGameSaveDataAccessObject writer = new JsonGameSaveDataAccessObject(file);
        assertEquals(Optional.empty(), writer.load());
        Game game = GameFixtures.drawerGame();
        GameSnapshot beforeOpening = game.snapshot();
        writer.save(beforeOpening);
        JsonGameSaveDataAccessObject reader = new JsonGameSaveDataAccessObject(file);
        assertEquals(beforeOpening, reader.load().orElseThrow());

        game.interact("drawer", "open", Optional.empty());
        game.useItems("door");
        game.submitAnswer("question", "007");
        game.move();
        GameSnapshot escaped = game.snapshot();
        writer.save(escaped);
        assertNotEquals(beforeOpening, escaped);
        assertEquals(escaped, reader.load().orElseThrow());
        JsonNode saved = json.readTree(Files.readString(file));
        assertEquals(4, saved.get("schemaVersion").intValue());
        assertEquals("drawer", saved.at("/objects/0/objectId").textValue());
        assertEquals("007", saved.at("/locks/1/trivia/expectedAnswer").textValue());
        assertTrue(saved.at("/items/0/roomId").isMissingNode());
        assertTrue(saved.at("/locks/0/trivia").isMissingNode());
        assertOnlySlotExists(file);
    }

    @Test
    void malformedOrUnreadableSaveReportsFailure() throws IOException {
        Path file = directory.resolve("save.json");
        JsonGameSaveDataAccessObject saves = new JsonGameSaveDataAccessObject(file);
        for (String invalid : List.of("", "null", "{", "{}", "{\"schemaVersion\":4,\"schemaVersion\":3}")) {
            Files.writeString(file, invalid);
            assertThrows(DataAccessException.class, saves::load, invalid);
        }
        assertThrows(DataAccessException.class, new JsonGameSaveDataAccessObject(directory)::load);
    }

    @Test
    void rejectsUnsupportedSchemaAndIncorrectTypesWithoutChangingTheSlot() throws IOException {
        Path file = directory.resolve("save.json");
        JsonGameSaveDataAccessObject saves = new JsonGameSaveDataAccessObject(file);
        saves.save(GameFixtures.drawerGame().snapshot());
        ObjectNode valid = (ObjectNode) json.readTree(Files.readString(file));
        ObjectNode missingRevealed = valid.deepCopy();
        ((ObjectNode) missingRevealed.at("/items/0")).remove("revealed");
        ObjectNode repeatedAction = valid.deepCopy();
        ((ObjectNode) repeatedAction.at("/objects/0")).putArray("completedActionIds").add("open").add("open");
        for (String invalid : List.of(valid.deepCopy().put("schemaVersion", 3).toString(),
                valid.deepCopy().put("templateVersion", 1.5).toString(),
                valid.deepCopy().put("templateId", 12).toString(),
                valid.deepCopy().put("status", 0).toString(),
                valid.toString().replace("\"revealed\":false", "\"revealed\":null"),
                missingRevealed.toString(), repeatedAction.toString(),
                valid.toString() + " {}")) {
            Files.writeString(file, invalid);
            assertThrows(DataAccessException.class, saves::load, invalid);
            assertEquals(invalid, Files.readString(file));
        }
    }

    @Test
    void partialWritePreservesThePreviousSaveAndCleansUp() throws IOException {
        Path file = directory.resolve("save.json");
        Game game = GameFixtures.drawerGame();
        new JsonGameSaveDataAccessObject(file).save(game.snapshot());
        byte[] previous = Files.readAllBytes(file);
        game.interact("drawer", "open", Optional.empty());

        JsonGameSaveDataAccessObject failing = new JsonGameSaveDataAccessObject(file) {
            @Override
            void writeSnapshot(Path temporary, GameSnapshot snapshot) throws IOException {
                Files.writeString(temporary, "{");
                throw new IOException("Interrupted write");
            }
        };
        assertThrows(DataAccessException.class, () -> failing.save(game.snapshot()));
        assertArrayEquals(previous, Files.readAllBytes(file));
        assertOnlySlotExists(file);
    }

    @Test
    void unsupportedAtomicReplacePreservesTheOldSlotAndCleansUp() throws IOException {
        Path file = directory.resolve("save.json");
        Game game = GameFixtures.drawerGame();
        new JsonGameSaveDataAccessObject(file).save(game.snapshot());
        byte[] previous = Files.readAllBytes(file);
        game.interact("drawer", "open", Optional.empty());
        GameSnapshot updated = game.snapshot();
        JsonGameSaveDataAccessObject failing = new JsonGameSaveDataAccessObject(file) {
            @Override
            void replaceSave(Path temporary) throws IOException {
                assertEquals(updated, new JsonGameSaveDataAccessObject(temporary).load().orElseThrow());
                throw new AtomicMoveNotSupportedException(temporary.toString(), file.toString(), "Unsupported");
            }
        };
        DataAccessException error = assertThrows(DataAccessException.class, () -> failing.save(updated));
        assertTrue(error.getCause() instanceof AtomicMoveNotSupportedException);
        assertArrayEquals(previous, Files.readAllBytes(file));
        assertOnlySlotExists(file);
    }

    private void assertOnlySlotExists(Path file) throws IOException {
        try (Stream<Path> files = Files.list(file.getParent())) {
            assertEquals(List.of(file), files.collect(Collectors.toList()));
        }
    }
}
