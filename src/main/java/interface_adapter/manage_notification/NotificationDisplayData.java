
package interface_adapter.manage_notification;

/**
 * Stores formatted notification information for presentation in the view.
 *
 * <p>This class contains the information needed to display a notification
 * in both the notification list and the notification details panel.</p>
 */
public class NotificationDisplayData {

  private final String notificationId;
  private final String title;
  private final String description;
  private final String location;
  private final String foodTypes;
  private final String relatedSubjects;
  private final String registration;
  private final String createdAt;
  private final boolean isRead;

  /**
   * Constructs NotificationDisplayData.
   *
   * @param notificationId the notification ID
   * @param title the associated food event title
   * @param description the food event description
   * @param location the formatted event location
   * @param foodTypes the formatted food types
   * @param relatedSubjects the formatted related subjects
   * @param registration the formatted registration requirement
   * @param createdAt the formatted notification creation time
   * @param isRead whether the notification has been read
   */
  public NotificationDisplayData(
          String notificationId,
          String title,
          String description,
          String location,
          String foodTypes,
          String relatedSubjects,
          String registration,
          String createdAt,
          boolean isRead) {

    this.notificationId = notificationId;
    this.title = title;
    this.description = description;
    this.location = location;
    this.foodTypes = foodTypes;
    this.relatedSubjects = relatedSubjects;
    this.registration = registration;
    this.createdAt = createdAt;
    this.isRead = isRead;
  }

  /**
   * Returns the notification ID.
   *
   * @return the notification ID
   */
  public String getNotificationId() {
    return notificationId;
  }

  /**
   * Returns the food event title.
   *
   * @return the event title
   */
  public String getTitle() {
    return title;
  }

  /**
   * Returns the food event description.
   *
   * @return the event description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Returns the formatted event location.
   *
   * @return the event location
   */
  public String getLocation() {
    return location;
  }

  /**
   * Returns the formatted food types.
   *
   * @return the food types
   */
  public String getFoodTypes() {
    return foodTypes;
  }

  /**
   * Returns the formatted related subjects.
   *
   * @return the related subjects
   */
  public String getRelatedSubjects() {
    return relatedSubjects;
  }

  /**
   * Returns the formatted registration requirement.
   *
   * @return the registration requirement
   */
  public String getRegistration() {
    return registration;
  }

  /**
   * Returns the formatted notification creation time.
   *
   * @return the creation time
   */
  public String getCreatedAt() {
    return createdAt;
  }

  /**
   * Checks whether the notification has been read.
   *
   * @return true if the notification has been read
   */
  public boolean isRead() {
    return isRead;
  }
}
