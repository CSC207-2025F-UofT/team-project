package use_case.signup;

/**
 *  Defines actions supported by signup case
 */
public interface SignupInputBoundary {

    void execute (SignupInputData inputData);

    // Switch to login view use case
    void switchToLoginView();
}
