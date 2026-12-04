package use_case.start_timer;

/**
 * The input boundary for the Start Timer Use Case.
 */
public interface StartTimerInputBoundary {
  /**
   * Executes the Start Timer Use Case.
   *
   * @param inputData the input data containing the session type
   */
  void execute(StartTimerInputData inputData);
}
