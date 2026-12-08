package UseCases.EditUserProfile;

import Boundary.OutputBoundary;

public interface EditUserProfileOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the edit user profile.
     */
    void prepareSuccessView(EditUserProfileOutputData outputData);

    /**
     * Prepares the failure view for the edit user profile.
     */
    void prepareSuccessView(EditUserProfileOutputData outputData);

    void prepareFailView(String errorMessage);

    /**
     * Switches to the profile view.
     */
    void switchToProfileView();
    
}
