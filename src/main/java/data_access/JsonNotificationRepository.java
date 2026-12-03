package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import entity.Notification;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import use_case.manage_notification.NotificationRepository;

/**
 * JSON file implementation of NotificationRepository.
 * Stores notifications persistently between application runs.
 */
public class JsonNotificationRepository implements NotificationRepository {

  private final List<Notification> notifications = new ArrayList<>();

  private final Gson gson = new GsonBuilder()
          .registerTypeAdapter(
                  LocalDateTime.class,
                  new LocalDateTimeAdapter().nullSafe()
          )
          .setPrettyPrinting()
          .create();

  private final Path filePath;

  /**
   * Constructs the repository and loads existing notifications.
   *
   * @param filePath the path to the JSON storage file
   */
  public JsonNotificationRepository(Path filePath) {
    this.filePath = filePath;
    loadFromFile();
  }

  /**
   * Saves a notification and persists the updated list.
   *
   * @param notification the notification to save
   */
  @Override
  public void save(Notification notification) {
    notifications.add(notification);
    saveToFile();
  }

  /**
   * Retrieves all stored notifications.
   *
   * @return a copy of the notification list
   */
  @Override
  public List<Notification> findAll() {
    return new ArrayList<>(notifications);
  }

  /**
   * Finds a notification by its ID.
   *
   * @param notificationId the ID to search for
   * @return an Optional containing the notification if found
   */
  @Override
  public Optional<Notification> findById(String notificationId) {
    for (Notification notification : notifications) {
      if (notification.getNotificationId().equals(notificationId)) {
        return Optional.of(notification);
      }
    }
    return Optional.empty();
  }

  /**
   * Updates an existing notification and persists the changes.
   *
   * @param notification the notification containing updated information
   */
  @Override
  public void update(Notification notification) {
    for (int i = 0; i < notifications.size(); i++) {
      if (notifications.get(i).getNotificationId()
              .equals(notification.getNotificationId())) {
        notifications.set(i, notification);
        saveToFile();
        return;
      }
    }
  }

  /**
   * Deletes a notification by ID and persists the changes.
   *
   * @param notificationId the ID of the notification to delete
   */
  @Override
  public void deleteById(String notificationId) {
    boolean removed = notifications.removeIf(
            notification -> notification.getNotificationId()
                    .equals(notificationId)
    );

    if (removed) {
      saveToFile();
    }
  }

  /**
   * Writes all notifications to the JSON file.
   */
  private void saveToFile() {
    Path parent = filePath.getParent();

    try {
      if (parent != null) {
        Files.createDirectories(parent);
      }

      try (Writer writer = Files.newBufferedWriter(filePath)) {
        gson.toJson(notifications, writer);
      }
    }
    catch (IOException e) {
      throw new IllegalStateException(
              "Failed to save notification data.", e
      );
    }
  }

  /**
   * Loads notifications from the JSON file if it exists.
   */
  private void loadFromFile() {
    if (!Files.exists(filePath)) {
      return;
    }

    try (Reader reader = Files.newBufferedReader(filePath)) {
      List<Notification> storedNotifications = gson.fromJson(
              reader,
              new com.google.gson.reflect.TypeToken<List<Notification>>() {
              }.getType()
      );

      if (storedNotifications != null) {
        notifications.clear();
        notifications.addAll(storedNotifications);
      }
    }
    catch (IOException e) {
      throw new IllegalStateException(
              "Failed to load notification data.", e
      );
    }
  }
}
