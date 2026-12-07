package use_case.signup;

import entity.User;
import entity.UserFactory;

public class SignupInteractor implements SignupInputBoundary{
    private final SignupDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary userPresenter;
    private final UserFactory userFactory;

    public SignupInteractor(SignupDataAccessInterface signupDataAccessInterface,
                            SignupOutputBoundary signupOutputBoundary,
                            UserFactory userFactory) {
        this.userDataAccessObject = signupDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData inputData) {
        String username = inputData.getUsername();
        String email = inputData.getEmail();
        String password = inputData.getPassword();
        String repeatPassword = inputData.getRepeatPassword();

    // USERNAME LOGIC
        if (username.isBlank()) {
            userPresenter.prepareFailView("Username cannot be empty.");
        }
        else if (userDataAccessObject.usernameExists(username)) {
            userPresenter.prepareFailView("Username already exists.");
        }

    // EMAIL LOGIC
        else if (email.isBlank()) {
            userPresenter.prepareFailView("Email cannot be empty.");
        }
        else if (!isValidEmail(email)) {
            userPresenter.prepareFailView("Please enter a valid UofT email.");
        }
        else if (userDataAccessObject.emailExists(email)) {
            userPresenter.prepareFailView("Email already exists.");
        }

    // PASSWORD LOGIC
        else if (password.length() < 8) {
            userPresenter.prepareFailView(
                    "Password must contain at least 8 characters.");
        }
        else if (!password.matches(".*[A-Z].*")) {
            userPresenter.prepareFailView(
                    "Password must contain at least one uppercase letter.");
        }
        else if (!password.matches(".*[!@#].*")) {
            userPresenter.prepareFailView(
                    "Password must contain at least one special character (!@#).");
        }
        else if (!password.equals(repeatPassword)) {
            userPresenter.prepareFailView("Passwords do not match.");
        }

        else {
    // ALL VALIDATIONS SATISFIED
            final User user = userFactory.createUser(username, password, email, false);

            // Saves data to Data Storage, sends to Output, and Success Presenter
            userDataAccessObject.save(user);
            final SignupOutputData signupOutputData =
                    new SignupOutputData(user.getUsername());
            userPresenter.prepareSuccessView(signupOutputData);
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("[^@\\s,]+@(mail\\.)?utoronto\\.ca");
    }

    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }
}
