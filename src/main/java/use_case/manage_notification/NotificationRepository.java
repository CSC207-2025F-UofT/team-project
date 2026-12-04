package use_case.manage_notification;

import entity.Notification;
import java.util.List;
import java.util.Optional;

/**
 * Defines the operations for storing and managing notifications.
 * Provides methods for saving, retrieving, updating, and deleting
 * notifications.
 */
public interface NotificationRepository {
  /**
   * Saves a notification to the repository.
   *
   * @param notification the notification to save
   */
  void save(Notification notification);

  /**
   * Retrieves all notifications from the repository.
   *
   * @return a list of all stored notifications
   */
  List<Notification> findAll();

  /**
   * Finds a notification by its unique ID.
   *
   * @param notificationId the ID of the notification to find
   * @return an Optional containing the notification if found,
   *         or an empty Optional if no matching notification exists
   */
  Optional<Notification> findById(String notificationId);

  /**
   * Updates an existing notification in the repository.
   *
   * @param notification the notification containing the updated information
   */
  void update(Notification notification);

  /**
   * Deletes a notification from the repository by its unique ID.
   *
   * @param notificationId the ID of the notification to delete
   */
  void deleteById(String notificationId);
}
