package data_access;

import entity.NotificationPreference;
import java.util.Optional;
import use_case.notification_preferences.NotificationPreferenceRepository;

/**
 * In-memory implementation of NotificationPreferenceRepository.
 * Stores a single user's notification preferences in memory.
 * The preferences are not saved after the application terminates.
 */

public class InMemoryNotificationPreferenceRepository
        implements NotificationPreferenceRepository {

  private NotificationPreference preference;

  @Override
  public void save(NotificationPreference preference) {
    this.preference = preference;
  }

  @Override
  public Optional<NotificationPreference> findPreference() {
    return Optional.ofNullable(preference);
  }
}