package use_case.start_timer;

/**
 * The output boundary for the Start Timer Use Case.
 */
public interface StartTimerOutputBoundary {
  /**
   * Prepares the success view after the timer has been started.
   *
   * @param outputData the output data containing the session duration
   *                   and session type
   */
  void prepareSuccessView(StartTimerOutputData outputData);

  /**
   * Updates the timer display during the countdown.
   *
   * @param timerString the remaining time formatted as a string
   */
  void updateTimerCountdown(String timerString);

  /**
   * Prepares the Start Timer View Model when the timer finishes running.
   *
   * @param finishedSessionType the type of session that has finished
   * @param nextDuration        the duration of the next session in minutes
   */
  void prepareTimerFinishedView(String finishedSessionType, int nextDuration);
}
