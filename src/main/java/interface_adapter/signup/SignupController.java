package interface_adapter.signup;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

public class SignupController {
    private final SignupInputBoundary userSignupUseCaseInteractor;

    public SignupController(SignupInputBoundary userSignupUseCaseInteractor) {
        this.userSignupUseCaseInteractor = userSignupUseCaseInteractor;
    }

    public void execute(String username, String password, String confirmPassword) {
        final SignupInputData signupInputData = new SignupInputData(username, password, confirmPassword);
        userSignupUseCaseInteractor.execute(signupInputData);
    }

    public void switchToLoginView() {
        userSignupUseCaseInteractor.switchToLoginView();
    }
}
