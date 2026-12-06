package app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests automatic demo initialization and preservation of runtime data.
 */
class DemoDataInitializerTest {

    @TempDir
    Path directory;

    private Path demoDirectory;
    private Path dataDirectory;

    private static final String SAMPLE_FOODS =
            "{\"schemaVersion\":1,\"foods\":[]}";

    private static final String SAMPLE_HISTORY =
            "{\"schemaVersion\":1,\"days\":[]}";

    @BeforeEach
    void setUp() throws IOException {
        demoDirectory = directory.resolve("demo");
        dataDirectory = directory.resolve("data");

        Files.createDirectories(demoDirectory);

        Files.writeString(
                demoDirectory.resolve("food_bank_sample.json"),
                SAMPLE_FOODS);

        Files.writeString(
                demoDirectory.resolve("user_history_sample.json"),
                SAMPLE_HISTORY);
    }

    @Test
    void initializesBothMissingDatabases() throws IOException {
        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals(SAMPLE_FOODS, Files.readString(
                dataDirectory.resolve("food_bank.json")));

        assertEquals(SAMPLE_HISTORY, Files.readString(
                dataDirectory.resolve("user_history.json")));
    }

    @Test
    void preservesExistingDatabases() throws IOException {
        Files.createDirectories(dataDirectory);

        Files.writeString(
                dataDirectory.resolve("food_bank.json"), "existing food");

        Files.writeString(
                dataDirectory.resolve("user_history.json"), "existing history");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("existing food", Files.readString(
                dataDirectory.resolve("food_bank.json")));

        assertEquals("existing history", Files.readString(
                dataDirectory.resolve("user_history.json")));
    }

    @Test
    void initializesMissingHistoryWithoutReplacingFoodBank()
            throws IOException {

        Files.createDirectories(dataDirectory);

        Files.writeString(
                dataDirectory.resolve("food_bank.json"), "existing food");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("existing food", Files.readString(
                dataDirectory.resolve("food_bank.json")));

        assertEquals(SAMPLE_HISTORY, Files.readString(
                dataDirectory.resolve("user_history.json")));
    }

    @Test
    void initializesMissingFoodBankWithoutReplacingHistory()
            throws IOException {

        Files.createDirectories(dataDirectory);

        Files.writeString(
                dataDirectory.resolve("user_history.json"), "existing history");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals(SAMPLE_FOODS, Files.readString(
                dataDirectory.resolve("food_bank.json")));

        assertEquals("existing history", Files.readString(
                dataDirectory.resolve("user_history.json")));
    }

    @Test
    void repeatedInitializationPreservesUserChanges()
            throws IOException {

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        Files.writeString(
                dataDirectory.resolve("user_history.json"),
                "updated history");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("updated history", Files.readString(
                dataDirectory.resolve("user_history.json")));
    }

    @Test
    void doesNotModifyDemoTemplates() throws IOException {
        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        Files.writeString(
                dataDirectory.resolve("food_bank.json"), "updated food");

        assertEquals(SAMPLE_FOODS, Files.readString(
                demoDirectory.resolve("food_bank_sample.json")));

        assertEquals(SAMPLE_HISTORY, Files.readString(
                demoDirectory.resolve("user_history_sample.json")));
    }

    @Test
    void reportsMissingSampleWithoutCreatingInvalidDatabase()
            throws IOException {

        Files.delete(demoDirectory.resolve("food_bank_sample.json"));

        assertThrows(IOException.class, () ->
                DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertFalse(Files.exists(
                dataDirectory.resolve("food_bank.json")));
    }
}
