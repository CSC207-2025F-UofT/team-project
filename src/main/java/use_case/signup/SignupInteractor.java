package use_case.signup;

import entity.User;
import use_case.login.LoginOutputData;

public class SignupInteractor implements SignupInputBoundary {
    private final SignupOutputBoundary signupPresenter;
    private final SignupDataAccessInterface userDataAccessObject;

    public SignupInteractor(SignupOutputBoundary signupPresenter,
                            SignupDataAccessInterface userDataAccessObject) {
        this.signupPresenter = signupPresenter;
        this.userDataAccessObject = userDataAccessObject;
    }

    @Override
    public void execute(SignupInputData signupInputData) {
        String username = signupInputData.getUsername();
        String password = signupInputData.getPassword();

        if (username.isEmpty()) {
            signupPresenter.prepareFailView("Username cannot be empty.");
        } else {
            if (password.isEmpty()) {
                signupPresenter.prepareFailView("Password cannot be empty.");
            } else {
                if (userDataAccessObject.existsByName(username)) {
                    signupPresenter.prepareFailView("Account with that username already exists.");
                } else {
                    final User user = new User(username, password);
                    userDataAccessObject.save(user);
                    signupPresenter.prepareSuccessView();
                }
            }
        }
    }

}
