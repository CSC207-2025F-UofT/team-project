package use_case.manage_notification;

/**
 * Input boundary for the manage notification use case.
 */
public interface ManageNotificationInputBoundary {

  /**
   * Executes the requested notification management operation.
   *
   * @param inputData the requested operation and its associated input data
   */
  void execute(ManageNotificationInputData inputData);
}