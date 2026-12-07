package interface_adapter.log_in;

import use_case.log_in.LoginInputBoundary;
import use_case.log_in.LoginInputData;

/**
 * Passes what the user typed on the Login page to the log_in use case.
 */
public class LoginController {
  private final LoginInputBoundary interactor;

  /** Creates a controller that forwards log in requests to the given use case. */
  public LoginController(LoginInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks the Log In use case to log in with the username and password the user typed. */
  public void execute(String username, String password) {
    LoginInputData inputData = new LoginInputData(username, password);
    interactor.execute(inputData);
  }
}