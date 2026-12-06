package use_case.sign_up;

import entity.User;

/** Creates a new account when the username is free and both fields are filled in. */
public class SignupInteractor implements SignupInputBoundary {
  private final SignupUserDataAccessInterface userDataAccess;
  private final SignupOutputBoundary presenter;

  /** Creates the interactor from user storage and a presenter. */
  public SignupInteractor(SignupUserDataAccessInterface userDataAccess,
      SignupOutputBoundary presenter) {
    this.userDataAccess = userDataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(SignupInputData inputData) {
    if (inputData.getUsername() == null || inputData.getUsername().isBlank()) {
      presenter.prepareFailView("Please input a valid username.");
      return;
    } else if (inputData.getPassword() == null || inputData.getPassword().isBlank()) {
      presenter.prepareFailView("Please input a valid password.");
      return;
    } else if (userDataAccess.existsByName(inputData.getUsername())) {
      presenter.prepareFailView("Username already exists! Please Login.");
      return;
    }

    User newAccount = new User(inputData.getUsername(), inputData.getPassword());
    userDataAccess.save(newAccount);
    presenter.prepareSuccessView(new SignupOutputData(newAccount.getUsername()));
  }
}
