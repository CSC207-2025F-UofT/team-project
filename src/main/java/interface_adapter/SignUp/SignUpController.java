package interface_adapter.SignUp;

import use_case.sign_up.SignUpInputBoundary;
import use_case.sign_up.SignUpInputData;

/**
 * Handles user registration requests.
 */
public class SignUpController {

  private final SignUpInputBoundary signUpInteractor;

  public SignUpController(SignUpInputBoundary signUpInteractor) {
    this.signUpInteractor = signUpInteractor;
  }

  /**
   * Executes a user registration request.
   *
   * @param username the requested username
   * @param password the requested password
   * @param name the user's name
   * @param zipCode the user's postal code
   * @param countryCode the user's country code
   * @param confirmPassword the password confirmation
   */
  public void execute(String username,
                      String password,
                      String name,
                      String zipCode,
                      String countryCode,
                      String confirmPassword) {
    SignUpInputData inputData = new SignUpInputData(
        username, password, name, zipCode, countryCode, confirmPassword);
    signUpInteractor.execute(inputData);
  }


}
