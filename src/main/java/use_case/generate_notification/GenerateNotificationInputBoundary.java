package use_case.generate_notification;

/**
 * Input boundary for the generate notification use case.
 */
public interface GenerateNotificationInputBoundary {

  /**
   * Executes the notification generation use case.
   *
   * @param inputData the input data containing the food event
   */
  void execute(GenerateNotificationInputData inputData);
}