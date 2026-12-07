package use_case.signup;
/*
Input boundary for sign up.
 */
public interface SignupInputBoundary {
    void execute(SignupInputData signupInputData);

    void switchToLoginView();
}
