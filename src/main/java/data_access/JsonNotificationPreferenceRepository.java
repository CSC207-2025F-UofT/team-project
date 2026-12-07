
package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import entity.NotificationPreference;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import use_case.notification_preferences.NotificationPreferenceRepository;

/**
 * JSON file implementation of NotificationPreferenceRepository.
 * Stores a single user's notification preferences persistently.
 */
public class JsonNotificationPreferenceRepository
        implements NotificationPreferenceRepository {

  private final Gson gson = new GsonBuilder()
          .setPrettyPrinting()
          .create();

  private final Path filePath;

  private NotificationPreference preference;

  /**
   * Constructs the repository and loads existing preferences.
   *
   * @param filePath the path to the JSON storage file
   */
  public JsonNotificationPreferenceRepository(Path filePath) {
    this.filePath = filePath;
    loadFromFile();
  }

  /**
   * Saves the notification preferences and persists them.
   *
   * @param preference the preferences to save
   */
  @Override
  public void save(NotificationPreference preference) {
    this.preference = preference;
    saveToFile();
  }

  /**
   * Retrieves the saved notification preferences.
   *
   * @return an Optional containing the preferences if available
   */
  @Override
  public Optional<NotificationPreference> findPreference() {
    return Optional.ofNullable(preference);
  }

  /**
   * Writes the preferences to the JSON file.
   */
  private void saveToFile() {
    Path parent = filePath.getParent();

    try {
      if (parent != null) {
        Files.createDirectories(parent);
      }

      try (Writer writer = Files.newBufferedWriter(filePath)) {
        gson.toJson(preference, writer);
      }
    }
    catch (IOException e) {
      throw new IllegalStateException(
              "Failed to save notification preferences.", e
      );
    }
  }

  /**
   * Loads preferences from the JSON file if it exists.
   */
  private void loadFromFile() {
    if (!Files.exists(filePath)) {
      return;
    }

    try (Reader reader = Files.newBufferedReader(filePath)) {
      preference = gson.fromJson(
              reader,
              NotificationPreference.class
      );
    }
    catch (IOException e) {
      throw new IllegalStateException(
              "Failed to load notification preferences.", e
      );
    }
  }
}
