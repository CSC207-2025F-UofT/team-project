package uses.login;

import entity.User;

import java.util.Optional;

public class LoginInteractor implements LoginInputBoundary {
    private final LoginDataAccessInterface userRepository;
    private final LoginOutputBoundary loginPresenter;

    public LoginInteractor(LoginDataAccessInterface userRepository,
                           LoginOutputBoundary loginOutputBoundary) {
        this.userRepository = userRepository;
        this.loginPresenter = loginOutputBoundary;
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
            loginOutputData = new LoginOutputData(user.getUsername(), user.getOutfitList());
        } catch (RuntimeException exception) {
            loginPresenter.prepareFailView("Could not log in. Please try again.");
            return;
        }
        loginPresenter.prepareSuccessView(loginOutputData);
    }
}