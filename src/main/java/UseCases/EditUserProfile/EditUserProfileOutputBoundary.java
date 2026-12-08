package UseCases.EditUserProfile;

import Boundary.OutputBoundary;

public interface EditUserProfileOutputBoundary extends OutputBoundary{
    /**
     * Prepares the failure view for the edit user profile.
     */
    void prepareSuccessView();

    /**
     * Prepares the failure view for the edit user profile.
     */
    void prepareFailView(String errorMessage);

    /**
     * Switches to the profile view.
     */
    void switchToProfileView();
    
}
