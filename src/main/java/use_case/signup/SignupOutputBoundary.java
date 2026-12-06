package use_case.signup;

/**
 * Presents registration results.
 */
public interface SignupOutputBoundary {

    /**
     * Presents a successful registration.
     *
     * @param outputData the registered account information
     */
    void prepareSuccessView(SignupOutputData outputData);

    /**
     * Presents a registration failure.
     *
     * @param errorMessage the reason registration failed
     */
    void prepareFailView(String errorMessage);
}