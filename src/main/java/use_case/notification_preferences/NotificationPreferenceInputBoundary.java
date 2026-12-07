package use_case.notification_preferences;

/**
 * Input boundary for the notification preference use case.
 */
public interface NotificationPreferenceInputBoundary {

  /**
   * Executes the requested notification preference operation.
   *
   * @param inputData the input data containing the requested operation
   */
  void execute(NotificationPreferenceInputData inputData);
}