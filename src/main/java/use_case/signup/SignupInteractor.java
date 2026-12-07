package use_case.signup;

import entity.User;
import entity.UserFactory;

/**
 * The Signup Interactor.
 */
public class SignupInteractor implements SignupInputBoundary {
    private final SignupDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary userPresenter;
    private final UserFactory userFactory;


    public SignupInteractor(SignupDataAccessInterface userDataAccessObject,
                            SignupOutputBoundary userPresenter,
                            UserFactory userFactory) {
        this.userDataAccessObject = userDataAccessObject;
        this.userPresenter = userPresenter;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData signupInputData) {
        if (userDataAccessObject.usernameExists(signupInputData.getUsername())) {
            userPresenter.prepareFailView("Username already exists");
        }
        else if (!signupInputData.getPassword().equals(signupInputData.getPasswordConfirm())) {
            userPresenter.prepareFailView("Passwords do not match");
        }
        else if (signupInputData.getUsername().isBlank()){
            userPresenter.prepareFailView("Username is required");
        }
        else if (signupInputData.getPassword().isBlank()){
            userPresenter.prepareFailView("Password is required");
        }
        else {
            final User user = userFactory.create(signupInputData.getUsername(), signupInputData.getPassword());
            userDataAccessObject.save(user);
            final SignupOutputData signupOutputData = new SignupOutputData(user.getUsername());
            userPresenter.prepareSuccessView(signupOutputData);
        }
    }

    @Override
    public void switchToLoginView() {
        userPresenter.switchToLoginView();
    }

}
