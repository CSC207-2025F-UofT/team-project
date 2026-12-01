package UseCases.Login;

import Boundary.OutputBoundary;

public interface LoginOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the login use case.
     */
    void prepareSuccessView(LoginOutputData outputData);

    /**
     * Prepares the failure view for the login use case.
     */
    void prepareFailView(String errorMessage);
}
