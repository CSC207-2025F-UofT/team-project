
package interface_adapter.manage_notification;

import entity.FoodEvent;
import entity.Location;
import entity.Notification;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import use_case.manage_notification.ManageNotificationOutputBoundary;
import use_case.manage_notification.ManageNotificationOutputData;

/**
 * Presenter for the manage notification use case.
 *
 * <p>Converts notification entities into display data
 * and updates the notification view model.</p>
 */
public class ManageNotificationPresenter
        implements ManageNotificationOutputBoundary {

  private static final DateTimeFormatter TIME_FORMATTER =
          DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

  private final ManageNotificationViewModel viewModel;

  /**
   * Constructs a ManageNotificationPresenter.
   *
   * @param viewModel the view model to update
   */
  public ManageNotificationPresenter(
          ManageNotificationViewModel viewModel) {

    this.viewModel = viewModel;
  }

  /**
   * Prepares the successful notification management view.
   *
   * @param outputData the output data containing notifications
   */
  @Override
  public void prepareSuccessView(
          ManageNotificationOutputData outputData) {

    List<NotificationDisplayData> displayData =
            outputData.getNotifications().stream()
                    .map(this::convertToDisplayData)
                    .collect(Collectors.toList());

    viewModel.setNotifications(displayData);
  }

  /**
   * Converts a notification entity into notification display data.
   *
   * @param notification the notification to convert
   * @return the converted notification display data
   */
  private NotificationDisplayData convertToDisplayData(
          Notification notification) {

    FoodEvent event = notification.getFoodEvent();
    Location location = event.getLocation();

    String formattedLocation =
            location.getBuilding().getBuildingName()
                    + ", Room " + location.getRoomNumber();

    String foodTypes = event.getFoodTypes().stream()
            .map(Enum::name)
            .collect(Collectors.joining(", "));

    String relatedSubjects = event.getRelatedSubjects().stream()
            .map(Enum::name)
            .collect(Collectors.joining(", "));

    String registration = event.isRegistrationRequired()
            ? "Required"
            : "Not required";

    String createdAt = notification.getCreatedAt()
            .format(TIME_FORMATTER);

    return new NotificationDisplayData(
            notification.getNotificationId(),
            event.getTitle(),
            event.getDescription(),
            formattedLocation,
            foodTypes,
            relatedSubjects,
            registration,
            createdAt,
            notification.isRead()
    );
  }
}
