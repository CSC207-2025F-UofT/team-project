package UseCases.EditUserProfile;

import Boundary.OutputBoundary;
import UseCases.SignUp.SignUpOutputData;

public interface EditUserProfileOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the edit user profile.
     */
    void prepareSuccessView(SignUpOutputData outputData);

    /**
     * Prepares the failure view for the edit user profile.
     */
    void prepareFailView(String errorMessage);

    /**
     * Switches to the profile view.
     */
    void switchToProfileView();
    
}
