package use_case.signup;

/**
 * Defines the registration use case.
 */
public interface SignupInputBoundary {

    /**
     * Validates the registration request and creates an account.
     *
     * @param inputData the submitted registration information
     */
    void execute(SignupInputData inputData);
}