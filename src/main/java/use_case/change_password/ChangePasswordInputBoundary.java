package use_case.change_password;

/**
 * The input boundary for the Change Password use case.
 */
public interface ChangePasswordInputBoundary {

    /**
     * Executes the change password use case.
     *
     * @param changePasswordInputData the input data
     */
    void execute(ChangePasswordInputData changePasswordInputData);
}