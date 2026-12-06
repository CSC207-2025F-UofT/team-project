package use_case.open_profile;

/** The input data for the Open Profile use case. */
public class OpenProfileInputData {

    private final String username;

    /**
     * Creates the input for viewing a profile.
     *
     * @param username the logged-in user
     */
    public OpenProfileInputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
