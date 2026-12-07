package use_case.signup;
/*
Input boundary for sign up.
 */
public interface SignupInputBoundary {
    /**
     * Executes the signup use case.
     * @param signupInputData the input data
     */
    void execute(SignupInputData signupInputData);

    /**
     * Executes the switch to login view use case.
     */
    void switchToLoginView();
}
