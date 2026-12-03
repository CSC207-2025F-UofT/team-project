package use_case.delete_account;

/**
 * The input data for the Delete Account use case.
 */
public class DeleteAccountInputData {

    private final String currentUsername;
    private final String enteredUsername;
    private final String password;
    private final boolean confirmed;

    public DeleteAccountInputData(String currentUsername, String enteredUsername, String password,
                                  boolean confirmed) {
        this.currentUsername = currentUsername;
        this.enteredUsername = enteredUsername;
        this.password = password;
        this.confirmed = confirmed;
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

    public boolean isConfirmed() {
        return confirmed;
    }
}