package use_case.signup;

import entity.User;
import entity.UserFactory;
import use_case.login.UserDataAccessException;

public class SignupInteractor implements SignupInputBoundary {

    private final SignupUserDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary signupPresenter;
    private final UserFactory userFactory;

    public SignupInteractor(
            SignupUserDataAccessInterface userDataAccessObject,
            SignupOutputBoundary signupPresenter,
            UserFactory userFactory) {

        this.userDataAccessObject = userDataAccessObject;
        this.signupPresenter = signupPresenter;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData signupInputData) {

        String username = signupInputData.getUsername();
        String password = signupInputData.getPassword();
        String repeatPassword = signupInputData.getRepeatPassword();

        if (username == null || username.isBlank()) {
            signupPresenter.prepareFailView(
                    "Username cannot be empty.");
            return;
        }

        if (password == null || password.isEmpty()) {
            signupPresenter.prepareFailView(
                    "Password cannot be empty.");
            return;
        }

        if (!password.equals(repeatPassword)) {
            signupPresenter.prepareFailView(
                    "Passwords do not match.");
            return;
        }

        try {
            if (userDataAccessObject.existsByName(username)) {
                signupPresenter.prepareFailView("Username already exists.");
                return;
            }
        } catch (UserDataAccessException e) {
            signupPresenter.prepareFailView("Could not check the username. Please try again.");
            return;
        }

        User user = userFactory.create(username, password);
        try {
            userDataAccessObject.save(user);
        } catch (UserDataAccessException e) {
            signupPresenter.prepareFailView("Could not confirm sign-up. Try logging in before signing up again.");
            return;
        }

        SignupOutputData signupOutputData =
                new SignupOutputData(username);

        signupPresenter.prepareSuccessView(signupOutputData);
    }
}
