
package use_case.Signup;

/**
 * Defines the actions available to the Signup Use Case controller.
 */
public interface SignupInputBoundary {

    /**
     * Processes a signup request.
     *
     * @param inputData the username and passwords submitted for signup
     */
    void execute(SignupInputData inputData);

    /**
     * Requests navigation from signup to the login view.
     */
    void switchToLoginView();
}
