package UseCases.Login;

import Entities.User;

import java.sql.SQLException;
import java.util.Optional;
import UseCases.Core.UseCaseManager;

public class LoginInteractor implements LoginInputBoundary {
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
        Optional<User> optUser;
        try {
            optUser = userDataAccessObject.findByUsername(username);

        } catch (SQLException e) {
           optUser = Optional.empty();
        }
        if (optUser.isEmpty()) {
            loginPresenter.prepareFailView(username + ": Account does not exist.");
        }
        else {
            final User user = optUser.orElseThrow();
            final String pwd = user.getPassword();
            if (!password.equals(pwd)) {
                loginPresenter.prepareFailView("Incorrect password.");
            }
            else {
                userDataAccessObject.setCurrentUsername(username);
                UseCaseManager.getInstance().setCurrentUser(user);

                final LoginOutputData loginOutputData = new LoginOutputData(user.getUsername());
                loginPresenter.prepareSuccessView(loginOutputData);
            }
        }
    }
}
