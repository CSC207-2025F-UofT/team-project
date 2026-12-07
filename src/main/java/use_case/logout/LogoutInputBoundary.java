package use_case.logout;

/**
 * Input Boundary for the logout use case.
 */
public interface LogoutInputBoundary {

    /**
     * Executes the logout use case. Afterwards, no user is logged in.
     */
    void execute();
}
