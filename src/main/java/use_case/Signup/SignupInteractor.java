package use_case.Signup;

import entities.User;
import entities.UserFactory;

/**
 * Implements the Signup Use Case by validating input, creating an account,
 * and reporting the outcome through the output boundary
 */
public class SignupInteractor implements SignupInputBoundary {
    private final SignupUserDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary userPresenter;
    private final UserFactory userFactory;

    /**
     * Creates the signup interactor with its data access, output, and user factory dependencies
     *
     * @param signupUserDataAccessInterface the interface used to look up and save users
     * @param signupOutputBoundary the boundary used to report signup results
     * @param userFactory the factory used to create users
     */
    public SignupInteractor(SignupUserDataAccessInterface signupUserDataAccessInterface,
                            SignupOutputBoundary signupOutputBoundary,
                            UserFactory userFactory){
        this.userDataAccessObject = signupUserDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = userFactory;
    }
    /**
     * Validates a signup request and saves the new user when it is valid
     * Reports an error for duplicate usernames, mismatched or empty passwords,
     * or an empty username
     *
     * @param signupInputData the submitted signup information
     */
    @Override
    public void execute(SignupInputData signupInputData){
        if(userDataAccessObject.existByName(signupInputData.getUsername())){
            userPresenter.prepareFailView("User exists");
        } else if (!signupInputData.getPassword().equals(signupInputData.getRepeatPassword())){
            userPresenter.prepareFailView("Pass don't match");
        } else if ("".equals(signupInputData.getPassword())) {
            userPresenter.prepareFailView("Pass can't be empty");
        } else if ("".equals(signupInputData.getUsername())){
            userPresenter.prepareFailView("Username can't be empty");
        } else{
            final User user = userFactory.create(signupInputData.getUsername(), signupInputData.getPassword());
            userDataAccessObject.save(user);

            final SignupOutputData signupOutputData = new SignupOutputData(user.getName());
            userPresenter.prepareSuccessView(signupOutputData);
        }
    }

    /**
     * Asks the output boundary to navigate to the login view
     */
    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }

}
