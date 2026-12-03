package UseCases.Login;

import Boundary.InputBoundary;

public interface LoginInputBoundary extends InputBoundary{

    /**
     * Executes the login use case.
     */
    void execute(LoginInputData loginInputData);
}
