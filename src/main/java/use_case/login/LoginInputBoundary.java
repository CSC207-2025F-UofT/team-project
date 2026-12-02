package use_case.login;

/**
 * Defines the login operation.
 */
public interface LoginInputBoundary {

    void execute(LoginInputData inputData);
}