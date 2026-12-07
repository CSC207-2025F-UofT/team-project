package use_case.notification_preferences;

import entity.NotificationPreference;
import java.util.Optional;

/**
 * Defines the operations for storing and retrieving notification preferences.
 * Provides methods for saving and accessing the user's notification preferences.
 */
public interface NotificationPreferenceRepository {

  /**
   * Saves the specified notification preferences to the repository.
   *
   * @param preference the notification preferences to save
   */
  void save(NotificationPreference preference);

  /**
   * Retrieves the currently saved notification preferences.
   *
   * @return an Optional containing the saved preferences if they exist,
   *         or an empty Optional if no preferences have been saved
   */
  Optional<NotificationPreference> findPreference();
}