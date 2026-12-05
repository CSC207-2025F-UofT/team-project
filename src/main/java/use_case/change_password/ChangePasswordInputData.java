package use_case.change_password;

/**
 * The input data for the Change Password use case.
 */
public class ChangePasswordInputData {

    private final String username;
    private final String currentPassword;
    private final String newPassword;
    private final String repeatNewPassword;

    /**
     * Creates the input for changing a password.
     *
     * @param username the logged-in user
     * @param currentPassword the password typed as the current one
     * @param newPassword the new password
     * @param repeatNewPassword the new password typed again
     */
    public ChangePasswordInputData(String username, String currentPassword,
                                   String newPassword, String repeatNewPassword) {
        this.username = username;
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.repeatNewPassword = repeatNewPassword;
    }

    public String getUsername() {
        return username;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getRepeatNewPassword() {
        return repeatNewPassword;
    }
}