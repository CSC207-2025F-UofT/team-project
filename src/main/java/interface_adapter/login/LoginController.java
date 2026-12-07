package interface_adapter.login;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/**
 * Handles user login requests.
 */
public class LoginController {

  private final LoginInputBoundary loginInteractor;

  public LoginController(LoginInputBoundary loginInteractor) {
    this.loginInteractor = loginInteractor;
  }

  /**
   * Executes a login request.
   *
   * @param username the submitted username
   * @param password the submitted password
   */
  public void execute(String username, String password) {
    LoginInputData inputData = new LoginInputData(username, password);

    loginInteractor.execute(inputData);
  }

}
