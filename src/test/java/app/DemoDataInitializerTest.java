package app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests safe initialization of the complete demonstration dataset.
 */
class DemoDataInitializerTest {

    private static final String SAMPLE_FOODS =
            "{\"schemaVersion\":1,\"foods\":[]}";

    private static final String SAMPLE_HISTORY =
            "{\"schemaVersion\":1,\"days\":[]}";

    @TempDir
    Path directory;

    private Path demoDirectory;
    private Path dataDirectory;
    private Path foodTarget;
    private Path historyTarget;

    @BeforeEach
    void setUp() throws IOException {
        demoDirectory = directory.resolve("demo");
        dataDirectory = directory.resolve("data");

        foodTarget = dataDirectory.resolve("food_bank.json");
        historyTarget = dataDirectory.resolve("user_history.json");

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

        assertEquals(SAMPLE_FOODS, Files.readString(foodTarget));
        assertEquals(SAMPLE_HISTORY, Files.readString(historyTarget));
    }

    @Test
    void preservesBothExistingDatabases() throws IOException {
        Files.createDirectories(dataDirectory);
        Files.writeString(foodTarget, "existing food");
        Files.writeString(historyTarget, "existing history");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("existing food", Files.readString(foodTarget));
        assertEquals("existing history", Files.readString(historyTarget));
    }

    @Test
    void rejectsMissingHistoryWithoutChangingFoodBank()
            throws IOException {

        Files.createDirectories(dataDirectory);
        Files.writeString(foodTarget, "existing food");

        IOException exception = assertThrows(IOException.class,
                () -> DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertTrue(exception.getMessage().contains(
                "only one runtime database exists"));

        assertEquals("existing food", Files.readString(foodTarget));
        assertFalse(Files.exists(historyTarget));
    }

    @Test
    void rejectsMissingFoodBankWithoutChangingHistory()
            throws IOException {

        Files.createDirectories(dataDirectory);
        Files.writeString(historyTarget, "existing history");

        IOException exception = assertThrows(IOException.class,
                () -> DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertTrue(exception.getMessage().contains(
                "only one runtime database exists"));

        assertEquals("existing history", Files.readString(historyTarget));
        assertFalse(Files.exists(foodTarget));
    }

    @Test
    void repeatedInitializationPreservesUserChanges()
            throws IOException {

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        Files.writeString(foodTarget, "updated food");
        Files.writeString(historyTarget, "updated history");

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("updated food", Files.readString(foodTarget));
        assertEquals("updated history", Files.readString(historyTarget));
    }

    @Test
    void doesNotModifyDemoTemplates() throws IOException {
        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        Files.writeString(foodTarget, "updated food");
        Files.writeString(historyTarget, "updated history");

        assertEquals(SAMPLE_FOODS, Files.readString(
                demoDirectory.resolve("food_bank_sample.json")));

        assertEquals(SAMPLE_HISTORY, Files.readString(
                demoDirectory.resolve("user_history_sample.json")));
    }

    @Test
    void missingFoodTemplateDoesNotCreateEitherDatabase()
            throws IOException {

        Files.delete(demoDirectory.resolve("food_bank_sample.json"));

        assertThrows(IOException.class,
                () -> DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertFalse(Files.exists(foodTarget));
        assertFalse(Files.exists(historyTarget));
    }

    @Test
    void missingHistoryTemplateDoesNotCreateEitherDatabase()
            throws IOException {

        Files.delete(demoDirectory.resolve("user_history_sample.json"));

        assertThrows(IOException.class,
                () -> DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertFalse(Files.exists(foodTarget));
        assertFalse(Files.exists(historyTarget));
    }

    @Test
    void existingDatabasesDoNotRequireDemoTemplates()
            throws IOException {

        Files.createDirectories(dataDirectory);
        Files.writeString(foodTarget, "existing food");
        Files.writeString(historyTarget, "existing history");

        Files.delete(demoDirectory.resolve("food_bank_sample.json"));
        Files.delete(demoDirectory.resolve("user_history_sample.json"));
        Files.delete(demoDirectory);

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        assertEquals("existing food", Files.readString(foodTarget));
        assertEquals("existing history", Files.readString(historyTarget));
    }

    @Test
    void successfulInitializationLeavesNoTemporaryFiles()
            throws IOException {

        DemoDataInitializer.initialize(demoDirectory, dataDirectory);

        try (Stream<Path> files = Files.list(dataDirectory)) {
            assertEquals(2L, files.count());
        }
    }

    @Test
    void normalStartupDoesNotAccessDemoDirectory()
            throws IOException {

        Path missingDemo = directory.resolve("missing-demo");

        Main.initializeDemoIfRequested(
                new String[0], missingDemo, dataDirectory);

        assertFalse(Files.exists(dataDirectory));
        assertFalse(Files.exists(missingDemo));
    }

    @Test
    void unrelatedArgumentsDoNotEnableDemoMode()
            throws IOException {

        Main.initializeDemoIfRequested(
                new String[]{"--other"}, demoDirectory, dataDirectory);

        assertFalse(Files.exists(foodTarget));
        assertFalse(Files.exists(historyTarget));
    }

    @Test
    void explicitDemoArgumentInitializesDataset()
            throws IOException {

        Main.initializeDemoIfRequested(
                new String[]{"--demo"}, demoDirectory, dataDirectory);

        assertEquals(SAMPLE_FOODS, Files.readString(foodTarget));
        assertEquals(SAMPLE_HISTORY, Files.readString(historyTarget));
    }

    @Test
    void invalidDataDirectoryDoesNotOverwriteExistingFile()
            throws IOException {

        Files.writeString(dataDirectory, "existing file");

        assertThrows(IOException.class,
                () -> DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory));

        assertEquals("existing file", Files.readString(dataDirectory));
    }
}
