package use_case.login;

import java.util.Objects;

import entity.User;
import use_case.authentication.PasswordVerifier;
import use_case.authentication.UserSession;

/**
 * Validates credentials and starts a user session.
 */
public class LoginInteractor implements LoginInputBoundary {

    private final LoginUserDataAccessInterface userDataAccess;
    private final PasswordVerifier passwordVerifier;
    private final UserSession userSession;
    private final LoginOutputBoundary presenter;

    public LoginInteractor(
            LoginUserDataAccessInterface userDataAccess,
            PasswordVerifier passwordVerifier,
            UserSession userSession,
            LoginOutputBoundary presenter) {
        this.userDataAccess = Objects.requireNonNull(userDataAccess);
        this.passwordVerifier = Objects.requireNonNull(passwordVerifier);
        this.userSession = Objects.requireNonNull(userSession);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(LoginInputData inputData) {
        if (inputData == null) {
            presenter.prepareFailView("Login details are required.");
            return;
        }

        if (userSession.getCurrentUser() != null) {
            presenter.prepareFailView("You are already logged in.");
            return;
        }

        String email = inputData.getEmail();
        String password = inputData.getPassword();

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {
            presenter.prepareFailView("Email and password are required.");
            return;
        }

        User user = userDataAccess.findByEmail(email.trim());

        if (user == null
                || !passwordVerifier.matches(
                password, user.getPasswordHash())) {
            presenter.prepareFailView("Invalid email or password.");
            return;
        }

        userSession.setCurrentUser(user);

        LoginOutputData outputData = new LoginOutputData(
                user.getUserId(), user.getDisplayName());
        presenter.prepareSuccessView(outputData);
    }
}