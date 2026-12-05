package use_case.login;

import entities.User;

import use_case.EmptyFieldsMessage;

import java.util.ArrayList;
import java.util.List;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: uses entities.User (getUserName instead of getName);
 * separate messages for an unknown username and a wrong password;
 * added switchToSignupView(); names each empty field before checking the account.
 */

/**
 * The Login Interactor.
 */
public class LoginInteractor implements LoginInputBoundary {
    private final LoginUserDataAccessInterface userDataAccessObject;
    private final LoginOutputBoundary loginPresenter;

    /**
     * Creates the Login interactor.
     *
     * @param userDataAccessInterface looks up accounts and remembers who is logged in
     * @param loginOutputBoundary shows the result of logging in
     */
    public LoginInteractor(LoginUserDataAccessInterface userDataAccessInterface,
                           LoginOutputBoundary loginOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.loginPresenter = loginOutputBoundary;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        final String username = loginInputData.getUsername();
        final String password = loginInputData.getPassword();

        final List<String> emptyFields = new ArrayList<>();
        if ("".equals(username)) {
            emptyFields.add("Username");
        }
        if ("".equals(password)) {
            emptyFields.add("Password");
        }

        if (!emptyFields.isEmpty()) {
            loginPresenter.prepareFailView(EmptyFieldsMessage.of(emptyFields));
        }
        else if (!userDataAccessObject.existsByName(username)) {
            loginPresenter.prepareFailView("Username does not exist.");
        }
        else if (!password.equals(userDataAccessObject.get(username).getPassword())) {
            loginPresenter.prepareFailView("Incorrect password.");
        }
        else {
            final User user = userDataAccessObject.get(username);
            userDataAccessObject.setCurrentUsername(username);

            final LoginOutputData loginOutputData = new LoginOutputData(user.getUserName());
            loginPresenter.prepareSuccessView(loginOutputData);
        }
    }

    @Override
    public void switchToSignupView() {
        loginPresenter.switchToSignupView();
    }
}