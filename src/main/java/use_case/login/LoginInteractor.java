
package use_case.login;

import entity.User;

public class LoginInteractor implements LoginInputBoundary {

    private final LoginDataAccessInterface userDataAccess;
    private final LoginOutputBoundary loginPresenter;
    private final LoginPasswordVerifier passwordVerifier;

    public LoginInteractor(
            LoginDataAccessInterface userDataAccess,
            LoginOutputBoundary loginPresenter,
            LoginPasswordVerifier passwordVerifier) {

        this.userDataAccess = userDataAccess;
        this.loginPresenter = loginPresenter;
        this.passwordVerifier = passwordVerifier;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        String username = loginInputData.getUsername();
        String password = loginInputData.getPassword();

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            loginPresenter.prepareFailView(
                    "Username and password are required.");
            return;
        }

        User user = userDataAccess.getUser(username);

        if (user == null || !passwordVerifier.verify(
                password, user.getPasswordHash())) {
            loginPresenter.prepareFailView(
                    "Invalid username or password.");
            return;
        }

        LoginOutputData outputData = new LoginOutputData(
                user.getUserId(),
                user.getUsername());

        loginPresenter.prepareSuccessView(outputData);
    }
}
