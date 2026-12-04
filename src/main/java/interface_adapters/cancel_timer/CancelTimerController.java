package interface_adapters.cancel_timer;

import use_case.cancel_timer.CancelTimerInputBoundary;

/**
 * Controller for the Cancel Timer Use Case.
 */
public class CancelTimerController {
  private final CancelTimerInputBoundary interactor;

  /**
   * Constructs a CancelTimerController with the given input boundary.
   *
   * @param interactor the use case interactor used to execute the Cancel Timer Use Case
   */
  public CancelTimerController(CancelTimerInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Executes the Cancel Timer Settings Use Case.
   */
  public void execute() {
    interactor.execute();
  }
}
