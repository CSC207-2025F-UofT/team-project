package use_case.change_username;

/**
 * The input boundary for the Change Username use case.
 */
public interface ChangeUsernameInputBoundary {

    /**
     * Executes the change username use case.
     *
     * @param changeUsernameInputData the input data
     */
    void execute(ChangeUsernameInputData changeUsernameInputData);
}