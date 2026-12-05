package use_case.delete_account;

/**
 * The input data for the Delete Account use case.
 */
public class DeleteAccountInputData {

    private final String currentUsername;
    private final String enteredUsername;
    private final String password;
    private final boolean confirmed;

    /**
     * Creates the input for deleting an account.
     *
     * @param currentUsername the logged-in user
     * @param enteredUsername the username typed to confirm
     * @param password the password typed to confirm
     * @param confirmed whether the user said yes in the confirmation dialog
     */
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