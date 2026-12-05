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

        Optional<User> maybeUser = userRepository.findByUsername(username);
        if (!userRepository.existsByName(username)) {
            loginPresenter.prepareFailView("Username does not exist.");
            return;
        }

        User user = maybeUser.get();
        if (!userRepository.verifyPassword(username, password)) {
            loginPresenter.prepareFailView("Password is incorrect");
            return;
        }

        LoginOutputData loginOutputData = new LoginOutputData(user.getUsername(), user.getOutfitList());
        loginPresenter.prepareSuccessView(loginOutputData);
    }
}