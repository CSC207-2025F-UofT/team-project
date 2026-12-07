package interface_adapter.manage_notification;

import use_case.manage_notification.ManageNotificationInputBoundary;
import use_case.manage_notification.ManageNotificationInputData;

/**
 * Controller for managing notifications.
 *
 * <p>Receives notification management requests from the view,
 * creates input data, and passes the requests to the input boundary.</p>
 */
public class ManageNotificationController {

  private final ManageNotificationInputBoundary interactor;

  /**
   * Constructs a ManageNotificationController.
   *
   * @param interactor the input boundary for managing notifications
   */
  public ManageNotificationController(
          ManageNotificationInputBoundary interactor) {

    this.interactor = interactor;
  }

  /**
   * Retrieves all notifications.
   */
  public void getNotifications() {
    ManageNotificationInputData inputData =
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.GET_NOTIFICATIONS,
                    null
            );

    interactor.execute(inputData);
  }

  /**
   * Marks a notification as read.
   *
   * @param notificationId the ID of the notification to mark as read
   */
  public void markAsRead(String notificationId) {
    ManageNotificationInputData inputData =
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.MARK_AS_READ,
                    notificationId
            );

    interactor.execute(inputData);
  }

  /**
   * Deletes a notification.
   *
   * @param notificationId the ID of the notification to delete
   */
  public void deleteNotification(String notificationId) {
    ManageNotificationInputData inputData =
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.DELETE_NOTIFICATION,
                    notificationId
            );

    interactor.execute(inputData);
  }
}
