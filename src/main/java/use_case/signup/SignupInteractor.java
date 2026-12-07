package use_case.signup;

import entity.Cuber;

public class SignupInteractor implements SignupInputBoundary {
    private final SignupUserDataAccessInterface userDataAccess;
    private final SignupOutputBoundary presenter;

    public SignupInteractor(SignupUserDataAccessInterface userDataAccess,
                            SignupOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SignupInputData inputData) {
        String username = inputData.getUsername().trim();
        String password = inputData.getPassword();

        if (username.isEmpty()) {
            presenter.prepareFailView("Username cannot be empty.");
        } else if (password.isEmpty()) {
            presenter.prepareFailView("Password cannot be empty.");
        } else if (!password.equals(inputData.getRepeatPassword())) {
            presenter.prepareFailView("Passwords don't match.");
        } else if (userDataAccess.existsByName(username)) {
            presenter.prepareFailView("Username already taken.");
        } else {
            userDataAccess.save(new Cuber(username, password));
            presenter.prepareSuccessView(new SignupOutputData(username));
        }
    }

    @Override
    public void switchToLoginView() {
        presenter.switchToLoginView();
    }
}