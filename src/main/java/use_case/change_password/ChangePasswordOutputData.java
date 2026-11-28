package use_case.change_password;

/**
 * The output data for the Change Password use case.
 */
public class ChangePasswordOutputData {

    private final String username;

    public ChangePasswordOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}