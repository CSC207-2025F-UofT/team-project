package uses.login;

import entity.User;
import uses.session.UserSession;

import java.util.Optional;

/**
 * Interactor for the log-in use case, which checks a username and password and starts the user's
 * session.
 */
public class LoginInteractor implements LoginInputBoundary {
    private final LoginDataAccessInterface userRepository;
    private final LoginOutputBoundary loginPresenter;
    private final UserSession session;

    public LoginInteractor(LoginDataAccessInterface userRepository,
                           LoginOutputBoundary loginOutputBoundary, UserSession session) {
        this.userRepository = userRepository;
        this.loginPresenter = loginOutputBoundary;
        this.session = session;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        String username = loginInputData.getUsername();
        String password = loginInputData.getPassword();

        LoginOutputData loginOutputData;
        try {
            Optional<User> maybeUser = userRepository.findByUsername(username);
            if (maybeUser.isEmpty()) {
                loginPresenter.prepareFailView("Username does not exist.");
                return;
            }
            if (!userRepository.verifyPassword(username, password)) {
                loginPresenter.prepareFailView("Password is incorrect.");
                return;
            }
            User user = maybeUser.get();
            loginOutputData = new LoginOutputData(user.getUsername());
            session.logIn(user);
        } catch (RuntimeException exception) {
            loginPresenter.prepareFailView("Could not log in. Please try again.");
            return;
        }
        loginPresenter.prepareSuccessView(loginOutputData);
    }
}
