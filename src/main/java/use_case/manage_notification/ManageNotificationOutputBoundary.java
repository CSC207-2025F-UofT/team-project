package use_case.manage_notification;

/**
 * Output boundary for the manage notification use case.
 */
public interface ManageNotificationOutputBoundary {

  /**
   * Prepares the view with the updated notification information.
   *
   * @param outputData the resulting notification data
   */
  void prepareSuccessView(ManageNotificationOutputData outputData);
}