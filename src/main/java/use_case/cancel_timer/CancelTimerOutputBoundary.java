package use_case.cancel_timer;

/**
 * The output boundary for the Cancel Timer Use Case.
 */
public interface CancelTimerOutputBoundary {
  /**
   * Prepares the success view after the timer has been successfully cancelled.
   */
  void prepareSuccessView();
}
