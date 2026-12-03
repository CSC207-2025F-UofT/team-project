package UseCases.EditUserProfile;

import Boundary.InputBoundary;

public interface EditUserProfileInputBoundary extends InputBoundary{
    /**
     * Executes the edit profile use case.
     */
    void execute(EditUserProfileInputData inputData);
}
