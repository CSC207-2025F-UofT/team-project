package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Initializes a complete demonstration dataset without replacing
 * existing runtime databases.
 *
 * <p>The food bank and user history are treated as a related dataset
 * to prevent mixing personal records with synthetic records.</p>
 */
public final class DemoDataInitializer {

    private static final String FOOD_SAMPLE = "food_bank_sample.json";
    private static final String HISTORY_SAMPLE = "user_history_sample.json";
    private static final String FOOD_DATABASE = "food_bank.json";
    private static final String HISTORY_DATABASE = "user_history.json";

    private DemoDataInitializer() {
    }

    /**
     * Initializes both runtime databases when neither exists.
     *
     * <p>Existing databases are preserved. If only one database exists,
     * initialization is rejected to avoid creating a mixed dataset.</p>
     *
     * @param demoDirectory directory containing demonstration templates
     * @param dataDirectory directory containing runtime databases
     * @throws IOException if initialization cannot be completed safely
     */
    public static synchronized void initialize(
            Path demoDirectory, Path dataDirectory) throws IOException {

        Path foodTarget = dataDirectory.resolve(FOOD_DATABASE);
        Path historyTarget = dataDirectory.resolve(HISTORY_DATABASE);

        boolean foodExists = Files.exists(foodTarget);
        boolean historyExists = Files.exists(historyTarget);

        if (foodExists && historyExists) {
            return;
        }

        if (foodExists != historyExists) {
            throw new IOException(
                    "Demo initialization skipped: only one runtime "
                            + "database exists. Back up your existing data "
                            + "before resetting the demonstration dataset.");
        }

        Path foodSource = demoDirectory.resolve(FOOD_SAMPLE);
        Path historySource = demoDirectory.resolve(HISTORY_SAMPLE);

        validateSource(foodSource);
        validateSource(historySource);

        Files.createDirectories(dataDirectory);

        installDataset(
                foodSource, historySource, foodTarget, historyTarget);
    }

    /**
     * Verifies that a required demonstration file is available.
     *
     * @param source demonstration template
     * @throws IOException if the template is missing or unreadable
     */
    private static void validateSource(Path source) throws IOException {
        if (!Files.isRegularFile(source) || !Files.isReadable(source)) {
            throw new IOException(
                    "Missing or unreadable demo file: " + source);
        }
    }

    /**
     * Stages both templates before installing the runtime databases.
     *
     * <p>Files are moved without replacement. If installation fails,
     * files installed by this attempt are cleaned up on a best-effort
     * basis. The two moves are not a single atomic transaction.</p>
     */
    private static void installDataset(
            Path foodSource,
            Path historySource,
            Path foodTarget,
            Path historyTarget) throws IOException {

        Path stagedFood = null;
        Path stagedHistory = null;

        boolean foodInstalled = false;

        try {
            stagedFood = Files.createTempFile(
                    foodTarget.getParent(), ".demo-food-", ".tmp");

            stagedHistory = Files.createTempFile(
                    historyTarget.getParent(), ".demo-history-", ".tmp");

            Files.copy(foodSource, stagedFood,
                    StandardCopyOption.REPLACE_EXISTING);

            Files.copy(historySource, stagedHistory,
                    StandardCopyOption.REPLACE_EXISTING);

            Files.move(stagedFood, foodTarget);
            foodInstalled = true;

            Files.move(stagedHistory, historyTarget);

        } catch (IOException | RuntimeException exception) {
            if (foodInstalled) {
                cleanup(foodTarget, exception);
            }

            cleanup(stagedFood, exception);
            cleanup(stagedHistory, exception);

            throw exception;
        }
    }

    /**
     * Attempts to remove a file created by the current initialization.
     *
     * @param path file to remove
     * @param originalFailure original initialization failure
     */
    private static void cleanup(Path path, Throwable originalFailure) {
        if (path == null) {
            return;
        }

        try {
            Files.deleteIfExists(path);
        } catch (IOException | RuntimeException cleanupFailure) {
            originalFailure.addSuppressed(cleanupFailure);
        }
    }
}
