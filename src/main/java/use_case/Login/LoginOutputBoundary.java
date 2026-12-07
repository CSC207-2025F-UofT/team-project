
package use_case.Login;

/**
 * Defines how the Login Use Case reports success or failure.
 */
public interface LoginOutputBoundary {

    /**
     * Updates view state to reflect a successful Login request.
     *
     * @param loginOutputData the result of a successful login
     */
    void prepareSuccessView(LoginOutputData loginOutputData);

    /**
     * Updates view state to reflect a failed Login request.
     *
     * @param errorMessage the message describing the failure
     */
    void prepareFailView(String errorMessage);
}
