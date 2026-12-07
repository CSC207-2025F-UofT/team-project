
package use_case.Signup;

import entities.User;
import entities.UserFactory;

/**
 * Implements the Signup Use Case by validating input, creating an account,
 * and reporting the outcome through the output boundary.
 */
public class SignupInteractor implements SignupInputBoundary {

    /**
     * The data access interface for user accounts.
     */
    private final SignupUserDataAccessInterface userDataAccessObject;

    /**
     * The output boundary for the Signup Use Case.
     */
    private final SignupOutputBoundary userPresenter;

    /**
     * The factory used to create user entities.
     */
    private final UserFactory userFactory;

    /**
     * Creates the signup interactor with the required dependencies.
     *
     * @param signupUserDataAccessInterface the user data access interface
     * @param signupOutputBoundary the boundary for reporting signup results
     * @param factory the factory used to create users
     */
    public SignupInteractor(
            final SignupUserDataAccessInterface signupUserDataAccessInterface,
            final SignupOutputBoundary signupOutputBoundary,
            final UserFactory factory) {
        this.userDataAccessObject = signupUserDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = factory;
    }

    /**
     * Validates a signup request and saves the new user when it is valid.
     * Reports an error for duplicate usernames, mismatched or empty passwords,
     * or an empty username.
     *
     * @param signupInputData the submitted signup information
     */
    @Override
    public void execute(final SignupInputData signupInputData) {
        if (userDataAccessObject.existByName(
                signupInputData.getUsername())) {
            userPresenter.prepareFailView("User exists");
        } else if (!signupInputData.getPassword().equals(
                signupInputData.getRepeatPassword())) {
            userPresenter.prepareFailView("Pass don't match");
        } else if ("".equals(signupInputData.getPassword())) {
            userPresenter.prepareFailView("Pass can't be empty");
        } else if ("".equals(signupInputData.getUsername())) {
            userPresenter.prepareFailView("Username can't be empty");
        } else {
            final User user = userFactory.create(
                    signupInputData.getUsername(),
                    signupInputData.getPassword());
            userDataAccessObject.save(user);

            final SignupOutputData signupOutputData =
                    new SignupOutputData(user.getName());
            userPresenter.prepareSuccessView(signupOutputData);
        }
    }

    /**
     * Asks the output boundary to navigate to the login view.
     */
    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }
}
