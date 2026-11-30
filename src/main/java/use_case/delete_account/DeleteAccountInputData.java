package use_case.delete_account;

/**
 * The input data for the Delete Account use case.
 */
public class DeleteAccountInputData {

    private final String currentUsername;
    private final String enteredUsername;
    private final String password;

    public DeleteAccountInputData(String currentUsername, String enteredUsername, String password) {
        this.currentUsername = currentUsername;
        this.enteredUsername = enteredUsername;
        this.password = password;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public String getEnteredUsername() {
        return enteredUsername;
    }

    public String getPassword() {
        return password;
    }
}