package use_case.manage_notification;

/**
 * Input data containing the requested notification management operation.
 */
public class ManageNotificationInputData {

  /**
   * Represents the available notification management operations.
   */
  public enum Action {
    GET_NOTIFICATIONS,
    MARK_AS_READ,
    DELETE_NOTIFICATION
  }

  private final Action action;
  private final String notificationId;

  /**
   * Constructs the input data for managing notifications.
   *
   * @param action the notification management operation to perform
   * @param notificationId the ID of the notification to manage,
   *                       or null when retrieving all notifications
   */
  public ManageNotificationInputData(
          Action action,
          String notificationId) {
    this.action = action;
    this.notificationId = notificationId;
  }

  /**
   * Returns the requested operation.
   *
   * @return the requested action
   */
  public Action getAction() {
    return action;
  }

  /**
   * Returns the notification identifier.
   *
   * @return the notification ID, or null when retrieving all notifications
   */
  public String getNotificationId() {
    return notificationId;
  }
}