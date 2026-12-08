package UseCases.ViewUserData;

import Boundary.InputBoundary;

public interface ViewUserDataInputBoundary extends InputBoundary{
    /**
     * Executes the view user data use case.
     */
    void execute(ViewUserDataInputData inputData);
}
