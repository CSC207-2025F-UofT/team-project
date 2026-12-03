package UseCases.Logout;

import Boundary.OutputBoundary;

public interface LogoutOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the logout use case.
     */
    void prepareSuccessView(LogoutOutputData outputData);

}
