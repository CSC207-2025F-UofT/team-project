package data_access.user_history.persistence;

import data_access.user_history.persistence.UserHistoryJsonData;
import data_access.user_history.persistence.UserHistoryJsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Tests reading and writing the user history file on disk. */
class UserHistoryJsonStorageTest {

    @TempDir
    Path tempDir;

    /**
     * Verifies that get file path.
     *
     * @return the file path
     */
    private Path getFilePath() {
        return tempDir.resolve("user_history.json");
    }

    /**
     * Verifies that create sample data.
     *
     * @return the resulting user history json data
     */
    private UserHistoryJsonData createSampleData() {
        UserHistoryJsonData data =
                UserHistoryJsonStorage.createEmptyData();

        UserHistoryJsonData.DayData day =
                new UserHistoryJsonData.DayData();

        day.date = "2026-11-27";

        data.days.add(day);

        return data;
    }

    /**
     * Verifies missing file returns empty history.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testMissingFileReturnsEmptyHistory() throws IOException {
        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        UserHistoryJsonData data = storage.load();

        assertEquals(Integer.valueOf(1), data.schemaVersion);
        assertTrue(data.days.isEmpty());
        assertFalse(Files.exists(getFilePath()));
    }

    /**
     * Verifies save creates json file.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testSaveCreatesJsonFile() throws IOException {
        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        storage.save(createSampleData());

        assertTrue(Files.exists(getFilePath()));
        assertTrue(Files.size(getFilePath()) > 0);
    }

    /**
     * Verifies data survives reload.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testDataSurvivesReload() throws IOException {
        UserHistoryJsonStorage firstStorage =
                new UserHistoryJsonStorage(getFilePath());

        firstStorage.save(createSampleData());

        UserHistoryJsonStorage secondStorage =
                new UserHistoryJsonStorage(getFilePath());

        UserHistoryJsonData restored = secondStorage.load();

        assertEquals(Integer.valueOf(1), restored.schemaVersion);
        assertEquals(1, restored.days.size());
        assertEquals("2026-11-27", restored.days.get(0).date);
    }

    /**
     * Verifies save creates parent directories.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testSaveCreatesParentDirectories() throws IOException {
        Path nestedPath = tempDir.resolve(
                "data/history/user_history.json");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(nestedPath);

        storage.save(createSampleData());

        assertTrue(Files.exists(nestedPath));
    }

    /**
     * Verifies save replaces previous data.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testSaveReplacesPreviousData() throws IOException {
        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        storage.save(createSampleData());

        UserHistoryJsonData updated = createSampleData();
        updated.days.get(0).date = "2026-11-28";

        storage.save(updated);

        UserHistoryJsonData restored = storage.load();

        assertEquals(1, restored.days.size());
        assertEquals("2026-11-28", restored.days.get(0).date);
    }

    /**
     * Verifies malformed json is rejected.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testMalformedJsonIsRejected() throws IOException {
        String malformed = "{ invalid json";

        Files.writeString(getFilePath(), malformed);

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        assertThrows(IOException.class, storage::load);

        assertEquals(malformed, Files.readString(getFilePath()));
    }

    /**
     * Verifies missing schema version is rejected.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testMissingSchemaVersionIsRejected() throws IOException {
        Files.writeString(getFilePath(),
                "{\"days\":[]}");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        assertThrows(IOException.class, storage::load);
    }

    /**
     * Verifies unsupported schema version is rejected.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testUnsupportedSchemaVersionIsRejected() throws IOException {
        Files.writeString(getFilePath(),
                "{\"schemaVersion\":99,\"days\":[]}");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        assertThrows(IOException.class, storage::load);
    }

    /**
     * Verifies missing day list is rejected.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testMissingDayListIsRejected() throws IOException {
        Files.writeString(getFilePath(),
                "{\"schemaVersion\":1}");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        assertThrows(IOException.class, storage::load);
    }

    /**
     * Verifies null day is rejected.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testNullDayIsRejected() throws IOException {
        Files.writeString(getFilePath(),
                "{\"schemaVersion\":1,\"days\":[null]}");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        assertThrows(IOException.class, storage::load);
    }

    /**
     * Verifies invalid save preserves existing file.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testInvalidSavePreservesExistingFile() throws IOException {
        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        storage.save(createSampleData());

        String originalContent =
                Files.readString(getFilePath());

        UserHistoryJsonData invalid = createSampleData();
        invalid.schemaVersion = 99;

        assertThrows(IOException.class,
                () -> storage.save(invalid));

        assertEquals(originalContent,
                Files.readString(getFilePath()));
    }

    /**
     * Verifies write failure is reported.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testWriteFailureIsReported() throws IOException {
        Path blockedParent = tempDir.resolve("blocked");

        Files.writeString(blockedParent, "Not a directory");

        Path invalidPath =
                blockedParent.resolve("user_history.json");

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(invalidPath);

        assertThrows(IOException.class,
                () -> storage.save(createSampleData()));

        assertEquals("Not a directory",
                Files.readString(blockedParent));
    }

    /**
     * Verifies temporary file is removed after saving.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testTemporaryFileIsRemovedAfterSaving() throws IOException {
        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(getFilePath());

        storage.save(createSampleData());

        try (var files = Files.list(tempDir)) {
            assertEquals(1L, files.count());
        }

        assertTrue(Files.exists(getFilePath()));
    }
}
