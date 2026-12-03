package use_case.manage_notification;

import entity.Notification;
import java.util.List;

/**
 * Output data containing the notifications after a management operation.
 */
public class ManageNotificationOutputData {

  private final List<Notification> notifications;

  /**
   * Constructs the output data for managing notifications.
   *
   * @param notifications the updated list of notifications
   */
  public ManageNotificationOutputData(List<Notification> notifications) {
    this.notifications = List.copyOf(notifications);
  }

  /**
   * Returns the updated notifications.
   *
   * @return an unmodifiable list of notifications
   */
  public List<Notification> getNotifications() {
    return notifications;
  }
}