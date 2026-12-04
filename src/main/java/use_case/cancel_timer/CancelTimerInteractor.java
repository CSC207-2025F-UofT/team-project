package use_case.cancel_timer;

/**
 * The Cancel Timer Interactor.
 */
public class CancelTimerInteractor implements CancelTimerInputBoundary {
  private final CancelTimerOutputBoundary presenter;
  private final CancelTimerDataAccessInterface dataAccess;

  /**
   * Constructs a CancelTimerInteractor with the given presenter and data access interface.
   *
   * @param presenter  the presenter used to prepare the success view
   * @param dataAccess the dao used to update the timer's running state
   */
  public CancelTimerInteractor(CancelTimerOutputBoundary presenter,
                               CancelTimerDataAccessInterface dataAccess) {
    this.presenter = presenter;
    this.dataAccess = dataAccess;
  }

  /**
   * Executes the Cancel Timer Use Case.
   */
  @Override
  public void execute() {
    dataAccess.setTimerRunning(false);

    presenter.prepareSuccessView();
  }
}
