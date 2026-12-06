package app;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import data_access.RescueGroupsPetDataAccess;

/**
 * Starts PawPortal.
 */
public class Main {

    /** Used when PAWPORTAL_ADMIN_INVITE_CODE is not set, so the team can create admin accounts. */
    private static final String DEFAULT_INVITE_CODE = "pawportal2026";
    /** The saved rescue cats live in the repository so every teammate sees the same listings. */
    private static final Path SAVED_LISTINGS = Path.of("data", "rescuegroups-listings.json");

    /**
     * Returns the folder that holds every saved file: users, pets, preferences and applications.
     *
     * @param configured the folder from PAWPORTAL_DATA_DIR, or null to use ~/.pawportal
     * @return the data folder
     */
    static Path dataDirectory(String configured) {
        if (configured == null || configured.isBlank()) {
            return Path.of(System.getProperty("user.home"), ".pawportal");
        }
        return Path.of(configured.strip());
    }

    static String rescueGroupsApiKey(Path projectDirectory, String environmentValue) throws IOException {
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.strip();
        }
        final Path config = projectDirectory.resolve("config.properties");
        if (!Files.isRegularFile(config)) {
            return "";
        }
        final Properties settings = new Properties();
        try (Reader reader = Files.newBufferedReader(config)) {
            settings.load(reader);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Could not read the local API configuration.", exception);
        }
        return settings.getProperty("RESCUEGROUPS_API_KEY", "").strip();
    }

    /**
     * Opens the main window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final Path dataDirectory = dataDirectory(System.getenv("PAWPORTAL_DATA_DIR"));
            final Path projectDirectory = Path.of(".");
            try {
                final RescueGroupsPetDataAccess listings = new RescueGroupsPetDataAccess(
                        rescueGroupsApiKey(projectDirectory, System.getenv("RESCUEGROUPS_API_KEY")),
                        projectDirectory.resolve(SAVED_LISTINGS));
                final AppBuilder builder = AppBuilder.forDataDirectory(dataDirectory, projectDirectory,
                        DEFAULT_INVITE_CODE, listings);
                final JFrame frame = builder.build();
                frame.setVisible(true);
                builder.loadExternalListings(listings);
                if (listings.isConfigured()) {
                    // Checks once a day; the listings are downloaded again only when the saved copy is a week old.
                    final int daily = Math.toIntExact(Duration.ofDays(1).toMillis());
                    new Timer(daily, event -> builder.loadExternalListings(listings)).start();
                }
            } catch (IOException | IllegalStateException exception) {
                JOptionPane.showMessageDialog(null, "Could not open the local PawPortal configuration or data.",
                        "PawPortal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
