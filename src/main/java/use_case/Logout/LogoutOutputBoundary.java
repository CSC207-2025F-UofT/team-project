
package use_case.Logout;

/**
 * Defines how the Logout Use Case reports completion.
 */
public interface LogoutOutputBoundary {

    /**
     * Updates view state to reflect a successful Logout request.
     *
     * @param logoutOutputData the result of a successful logout
     */
    void prepareSuccessView(LogoutOutputData logoutOutputData);
}
