package use_case.logout;

import use_case.signup.SignupOutputData;

/** The Logout Interactor. */
public class LogoutInteractor implements LogoutInputBoundary {
  private LogoutUserDataAccessInterface userDataAccessObject;
  private LogoutOutputBoundary logoutPresenter;

  /** Creates an interactor with the given data access objects and presenter. */
  public LogoutInteractor(
      LogoutUserDataAccessInterface userDataAccessInterface,
      LogoutOutputBoundary logoutOutputBoundary) {
    this.userDataAccessObject = userDataAccessInterface;
    this.logoutPresenter = logoutOutputBoundary;
  }

  @Override
  public void execute() {
    String name = userDataAccessObject.getCurrentUsername();
    // * set the current username to null in the DAO
    userDataAccessObject.setCurrentUsername(null);
    // * instantiate the `LogoutOutputData`, which needs to contain the username.
    final LogoutOutputData logoutOutputData = new LogoutOutputData(name);
    // * tell the presenter to prepare a success view.
    logoutPresenter.prepareSuccessView(logoutOutputData);
  }
}
