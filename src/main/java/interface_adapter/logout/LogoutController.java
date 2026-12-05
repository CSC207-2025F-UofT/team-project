package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/** The controller for the Logout Use Case. */
public class LogoutController {

  private LogoutInputBoundary logoutUseCaseInteractor;

  /** Creates a controller that delegates to the given interactor. */
  public LogoutController(LogoutInputBoundary logoutUseCaseInteractor) {
    this.logoutUseCaseInteractor = logoutUseCaseInteractor;
  }

  /** Executes the Logout Use Case. */
  public void execute() {
    logoutUseCaseInteractor.execute();
  }
}
