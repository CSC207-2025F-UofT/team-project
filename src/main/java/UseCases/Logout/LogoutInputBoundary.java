package UseCases.Logout;

import Boundary.InputBoundary;

public interface LogoutInputBoundary extends InputBoundary{

    /**
     * Executes the logout use case.
     */
    void execute();
}
