package use_case.change_password;

/**
 * The output data for the Change Password use case.
 */
public class ChangePasswordOutputData {

    private final String username;

    /**
     * Creates the output of a password change.
     *
     * @param username the user whose password changed
     */
    public ChangePasswordOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}