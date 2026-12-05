package use_case.change_username;

/**
 * The output data for the Change Username use case.
 */
public class ChangeUsernameOutputData {

    private final String newUsername;

    /**
     * Creates the output of a username change.
     *
     * @param newUsername the new username
     */
    public ChangeUsernameOutputData(String newUsername) {
        this.newUsername = newUsername;
    }

    public String getNewUsername() {
        return newUsername;
    }
}