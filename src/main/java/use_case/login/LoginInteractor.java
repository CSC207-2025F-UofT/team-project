package use_case.login;

import entity.User;

public class LoginInteractor implements LoginInputBoundary {
    private final LoginOutputBoundary loginPresenter;
    private final LoginDataAccessInterface userDataAccessObject;

    public LoginInteractor(LoginOutputBoundary loginPresenter,
                           LoginDataAccessInterface userDataAccessObject) {
        this.loginPresenter = loginPresenter;
        this.userDataAccessObject = userDataAccessObject;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        String username = loginInputData.getUsername();
        String password = loginInputData.getPassword();

        if (!userDataAccessObject.existsByName(username)) {
                    loginPresenter.prepareFailView("Account with that username does not exist.");
        } else {
            final String user_password = userDataAccessObject.get(username).getPassword();
            if (!password.equals(user_password)) {
                loginPresenter.prepareFailView("Incorrect password.");
            } else {
                final User user = userDataAccessObject.get(loginInputData.getUsername());

                final LoginOutputData loginOutputData = new LoginOutputData(user.getUsername(), user.getPassword());
                loginPresenter.prepareSuccessView(loginOutputData);
            }
        }
    }


}
