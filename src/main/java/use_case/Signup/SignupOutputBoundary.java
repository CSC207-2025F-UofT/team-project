package use_case.Signup;

/**
 * Defines how the Signup Use Case reports results and requests navigation
 */
public interface SignupOutputBoundary {
    /**
     * Presents a successful account registration
     *
     * @param outputData the information about the successfully created account
     */
    void prepareSuccessView(SignupOutputData outputData);
    /**
     * Presents an error that prevents account registration
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
    /**
     * Requests navigation to the login view
     */
    void switchToLoginView();

}
