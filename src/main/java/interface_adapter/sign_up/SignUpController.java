package interface_adapter.sign_up;

import use_case.sign_up.SignupInputBoundary;
import use_case.sign_up.SignupInputData;

/**
 * Passes what the user typed on the Signup page to the sign_up use case.
 */
public class SignUpController {
  private final SignupInputBoundary interactor;

  /** Creates a controller that forwards sign up requests to the given use case. */
  public SignUpController(SignupInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks the Sign Up use case to create an account with the username and password typed. */
  public void execute(String username, String password) {
    SignupInputData inputData = new SignupInputData(username, password);
    interactor.execute(inputData);
  }
}
