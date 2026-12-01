package use_case.sign_up;

import entity.Country;
import entity.StudentTaskUser;
import entity.StudentUserFactory;

/** Validates registration information, creates an account and saves it. */
public class SignUpInteractor implements SignUpInputBoundary {
    private final SignUpUserDataAccessInterface signUpDataAccessObject;
    private final SignUpOutputBoundary signUpPresenter;
    private final StudentUserFactory userFactory;

    /**
     * @param signUpDataAccessObject the shared user data access interface
     * @param signUpPresenter the output boundary for registration results
     * @param userFactory the application-wide factory with the next available user ID
     */
    public SignUpInteractor(SignUpUserDataAccessInterface signUpDataAccessObject,
                            SignUpOutputBoundary signUpPresenter,
                            StudentUserFactory userFactory) {
        this.signUpDataAccessObject = signUpDataAccessObject;
        this.signUpPresenter = signUpPresenter;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignUpInputData inputData) {
        String username = inputData.getUsername() == null ? "": inputData.getUsername().trim();
        String password = inputData.getPassword();
        Country country = inputData.getCountryCode();

        // check if all the inputs are valid.
        if (username == null || username.isBlank()) {
            signUpPresenter.prepareFailView("Username is required.");
            return;
        }
        if (password == null || password.isEmpty()) {
            signUpPresenter.prepareFailView("Password is required.");
            return;
        }
        if (country == null) {
            signUpPresenter.prepareFailView("Please select a country.");
            return;
        }

        // if the username is already used, let the user try another one.
        if (signUpDataAccessObject.existsByUsername(username)) {
            signUpPresenter.prepareFailView("Username already exists.");
            return;
        }

        // If all conditions passed, create thew new user.
        StudentTaskUser newUser;
        try {
            newUser = userFactory.createStudentUser(username, password, country);
        } catch (IllegalStateException exception) {
            // The factory has exhausted its available user IDs.
            signUpPresenter.prepareFailView(exception.getMessage());
            return;
        }

        // Let the DAO save the user.
        boolean saved = signUpDataAccessObject.saveUser(
                newUser, userFactory.getNextUniqueId());

        if (!saved) {
            signUpPresenter.prepareFailView("Account could not be created.");
            return;
        }

        SignUpOutputData outputData = new SignUpOutputData(
                newUser.getUniqueUserId(),
                newUser.getUsername()
        );

        //prepare the success view.
        signUpPresenter.prepareSuccessView(outputData);
    }
}
