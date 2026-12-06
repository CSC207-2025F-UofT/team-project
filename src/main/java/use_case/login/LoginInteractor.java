package use_case.login;

import entity.User;

/**
 * The Login Interactor.
 */
public class LoginInteractor implements LoginInputBoundary {
    /** The message shown when the username or the password is wrong. */
    static final String LOGIN_FAILED_MESSAGE = "Incorrect username or password.";

    private final LoginUserDataAccessInterface userDataAccessObject;
    private final LoginOutputBoundary loginPresenter;

    public LoginInteractor(LoginUserDataAccessInterface userDataAccessInterface,
                           LoginOutputBoundary loginOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.loginPresenter = loginOutputBoundary;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        final String username = loginInputData.getUsername();
        final String password = loginInputData.getPassword();
        // Use the same message for both cases, so the login page does not
        // reveal whether a username exists.
        if (!userDataAccessObject.existsByName(username)
                || !password.equals(userDataAccessObject.get(username).getPassword())) {
            loginPresenter.prepareFailView(LOGIN_FAILED_MESSAGE);
        }
        else {
            final User user = userDataAccessObject.get(username);

            userDataAccessObject.setCurrentUsername(username);

            final LoginOutputData loginOutputData = new LoginOutputData(user.getUsername());
            loginPresenter.prepareSuccessView(loginOutputData);
        }
    }
}
