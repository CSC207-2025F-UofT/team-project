package use_case.delete_account;

/**
 * The output data for the Delete Account use case.
 */
public class DeleteAccountOutputData {

    private final String username;

    /**
     * Creates the output of a deleted account.
     *
     * @param username the deleted account's username
     */
    public DeleteAccountOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}