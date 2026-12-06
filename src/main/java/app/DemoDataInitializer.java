package app;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Initializes missing runtime databases from the presentation dataset.
 *
 * <p>Existing user data is never overwritten. Demo files remain
 * unchanged and are used only as initial database templates.</p>
 */
public final class DemoDataInitializer {

    private DemoDataInitializer() {
    }

    /**
     * Initializes each missing runtime database independently.
     *
     * @param demoDirectory directory containing the sample JSON files
     * @param dataDirectory directory containing the runtime databases
     * @throws IOException if a required sample cannot be copied
     */
    public static void initialize(
            Path demoDirectory, Path dataDirectory) throws IOException {

        Files.createDirectories(dataDirectory);

        initializeFile(
                demoDirectory.resolve("food_bank_sample.json"),
                dataDirectory.resolve("food_bank.json"));

        initializeFile(
                demoDirectory.resolve("user_history_sample.json"),
                dataDirectory.resolve("user_history.json"));
    }

    /**
     * Copies a sample database only when its runtime file is missing.
     *
     * @param source the demonstration database
     * @param destination the runtime database
     * @throws IOException if the copy fails
     */
    private static void initializeFile(
            Path source, Path destination) throws IOException {

        if (Files.exists(destination)) {
            return;
        }

        try {
            Files.copy(source, destination);
        } catch (FileAlreadyExistsException exception) {
            // Another initialization has already created the file.
            // Preserve that file rather than overwriting it.
        }
    }
}
