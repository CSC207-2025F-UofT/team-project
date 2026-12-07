
package interface_adapter.manage_notification;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * View model for managing notifications.
 *
 * <p>Stores notification display data and notifies the view
 * when the notification list changes.</p>
 */
public class ManageNotificationViewModel {

  private final PropertyChangeSupport support =
          new PropertyChangeSupport(this);

  private List<NotificationDisplayData> notifications =
          new ArrayList<>();

  /**
   * Returns the notification display data.
   *
   * @return the current notification display data
   */
  public List<NotificationDisplayData> getNotifications() {
    return notifications;
  }

  /**
   * Updates the notification display data.
   *
   * @param notifications the updated notification display data
   */
  public void setNotifications(
          List<NotificationDisplayData> notifications) {

    List<NotificationDisplayData> oldNotifications = this.notifications;

    this.notifications = new ArrayList<>(notifications);

    support.firePropertyChange(
            "notifications",
            oldNotifications,
            this.notifications
    );
  }

  /**
   * Adds a property change listener.
   *
   * @param listener the listener to add
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
