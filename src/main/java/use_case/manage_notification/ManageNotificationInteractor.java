package use_case.manage_notification;

import entity.Notification;
import java.util.List;
import java.util.Optional;

/**
 * Interactor responsible for managing notifications.
 * Retrieves notifications, marks notifications as read,
 * and deletes notifications.
 */
public class ManageNotificationInteractor
        implements ManageNotificationInputBoundary {

  private final NotificationRepository repository;
  private final ManageNotificationOutputBoundary presenter;

  /**
   * Constructs a ManageNotificationInteractor with its dependencies.
   *
   * @param repository the repository used to store and manage notifications
   * @param presenter the output boundary for presenting notification results
   */
  public ManageNotificationInteractor(
          NotificationRepository repository,
          ManageNotificationOutputBoundary presenter) {
    this.repository = repository;
    this.presenter = presenter;
  }

  /**
   * Executes the requested notification management operation.
   * Retrieves all notifications, marks a notification as read,
   * or deletes a notification depending on the specified action.
   * After the operation, the updated notification list is sent
   * to the presenter.
   *
   * @param inputData the requested operation and its associated input data
   */
  @Override
  public void execute(ManageNotificationInputData inputData) {

    switch (inputData.getAction()) {
      case GET_NOTIFICATIONS:
        break;

      case MARK_AS_READ:
        markNotificationAsRead(inputData.getNotificationId());
        break;

      case DELETE_NOTIFICATION:
        deleteNotification(inputData.getNotificationId());
        break;

      default:
        throw new IllegalArgumentException(
                "Unsupported notification management action");
    }

    List<Notification> notifications = repository.findAll();

    ManageNotificationOutputData outputData =
            new ManageNotificationOutputData(notifications);

    presenter.prepareSuccessView(outputData);
  }

  /**
   * Marks the specified notification as read.
   * If the notification exists, its read status is updated
   * in the repository. If it does not exist, no action is performed.
   *
   * @param notificationId the ID of the notification to mark as read
   */
  private void markNotificationAsRead(String notificationId) {

    Optional<Notification> notification =
            repository.findById(notificationId);

    if (notification.isPresent()) {
      notification.get().markAsRead();
      repository.update(notification.get());
    }
  }

  /**
   * Deletes the specified notification from the repository.
   * If no notification with the given ID exists, no action is performed.
   *
   * @param notificationId the ID of the notification to delete
   */
  private void deleteNotification(String notificationId) {
    repository.deleteById(notificationId);
  }
}