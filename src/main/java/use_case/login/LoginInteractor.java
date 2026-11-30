package use_case.login;

import entity.StudentTaskUser;

public class LoginInteractor implements LoginInputBoundary {
    private final LoginDataAccessInterface userDataAccess;
    private final LoginOutputBoundary presenter;

    public LoginInteractor(LoginDataAccessInterface userDataAccess,
                           LoginOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoginInputData inputData) {
        if (inputData == null) {
            presenter.prepareFailView("Login request cannot be empty.");
            return;
        }

        String username = inputData.getUsername() == null ? "" : inputData.getUsername().trim();
        String password = inputData.getPassword() == null ? "" : inputData.getPassword();

        if (username.isEmpty()) {
            presenter.prepareFailView("Username cannot be empty.");
            return;
        }
        if (password.isEmpty()) {
            presenter.prepareFailView("Password cannot be empty.");
            return;
        }
        if (!userDataAccess.existsByUsername(username)) {
            presenter.prepareFailView("Username does not exist.");
            return;
        }

        StudentTaskUser user = userDataAccess.getByUsername(username);
        if (user == null || !password.equals(user.getPassword())) {
            presenter.prepareFailView("Incorrect password.");
            return;
        }

        LoginOutputData outputData = new LoginOutputData(
                user.getUniqueUserId(),
                user.getUsername(),
                user.getTasks()
        );
        presenter.prepareSuccessView(outputData);
    }
}