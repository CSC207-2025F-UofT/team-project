package use_case.notification_preferences;

/**
 * Output boundary for the notification preference use case.
 */
public interface NotificationPreferenceOutputBoundary {

  /**
   * Prepares the successful notification preference view.
   *
   * @param outputData the output data containing the saved preferences
   */
  void prepareSuccessView(NotificationPreferenceOutputData outputData);
}