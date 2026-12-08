package UseCases.ViewUserData;

import Boundary.OutputBoundary;

public interface ViewUserDataOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the view user data use case.
     */
    void prepareSuccessView(ViewUserDataOutputData outputData);

    /**
     * Prepares the failure view for the view user data use case.
     */
    void prepareFailView(String errorMessage);
}
