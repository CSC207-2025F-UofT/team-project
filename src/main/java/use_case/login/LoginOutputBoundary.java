package use_case.login;

/**
 * Presents the result of a login attempt.
 */
public interface LoginOutputBoundary {

    void prepareSuccessView(LoginOutputData outputData);

    void prepareFailView(String errorMessage);
}