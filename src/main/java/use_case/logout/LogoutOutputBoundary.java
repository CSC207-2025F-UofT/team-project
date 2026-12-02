package use_case.logout;

/**
 * Presents the result of a logout attempt.
 */
public interface LogoutOutputBoundary {

    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}