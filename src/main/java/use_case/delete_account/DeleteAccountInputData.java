package use_case.delete_account;

/**
 * The input data for the Delete Account use case.
 */
public class DeleteAccountInputData {

    private final String username;
    private final String password;

    public DeleteAccountInputData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}