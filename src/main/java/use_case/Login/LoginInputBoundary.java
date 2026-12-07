
package use_case.Login;

/**
 * Defines the operation for executing the Login Use Case.
 */
public interface LoginInputBoundary {

    /**
     * Executes the Login Use Case.
     *
     * @param loginInputData the credentials submitted for login
     */
    void execute(LoginInputData loginInputData);
}
