
package use_case.login;

import entity.user.User;
import entity.user.UserSession;
import use_case.sign_up.PasswordHasher;

/**
 * Handles user authentication and session initialization.
 */

public class LoginInteractor implements LoginInputBoundary {

  private final LoginAccessInterface userDatabase;
  private final LoginOutputBoundary presenter;
  private final PasswordHasher passwordHasher;
  private final UserSession userSession;

  /**
   * Constructs the login interactor.
   *
   * @param userDatabase the user data access interface
   * @param presenter the login output boundary
   * @param passwordHasher the password verification service
   * @param userSession the authenticated user session
   */

  public LoginInteractor(
          LoginAccessInterface userDatabase,
          LoginOutputBoundary presenter,
          PasswordHasher passwordHasher,
          UserSession userSession) {
    this.userDatabase = userDatabase;
    this.presenter = presenter;
    this.passwordHasher = passwordHasher;
    this.userSession = userSession;

  }

  @Override
  public void execute(LoginInputData inputData) {
    String username = inputData.getUsername();
    String password = inputData.getPassword();

    if (username == null || username.isBlank()
        || password == null || password.isBlank()) {
      presenter.prepareFailView("Please complete all required fields.");
      return;
    }

    User user = userDatabase.getUser(username.strip());

    if (user == null || !passwordHasher.verify(password, user.getPasswordH())) {
      presenter.prepareFailView(
          "Invalid username or password.");
      return;
    }

    LoginOutputData outputData = new LoginOutputData(
        user.getId(),
        user.getUsername(),
        user.getName(),
        user.getZipCode(),
        user.getCountryCode()
    );

    userSession.login(user.getUsername());
    presenter.prepareSuccessView(outputData);


  }
}
