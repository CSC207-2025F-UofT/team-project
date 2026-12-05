package use_case.logout;

/*
 * Copied from the CSC207 ca-login example (Fall 2025 lab version):
 * https://github.com/annie-yts/ca-login
 */

/**
 * The output boundary for the Logout Use Case.
 */
public interface LogoutOutputBoundary {
    /**
     * Prepares the success view for the Logout Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(LogoutOutputData outputData);

}