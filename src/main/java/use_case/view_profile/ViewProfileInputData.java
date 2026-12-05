package use_case.view_profile;

/**
 * The input data for the View Profile use case.
 */
public class ViewProfileInputData {

    private final String username;

    /**
     * Creates the input for viewing a profile.
     *
     * @param username the logged-in user
     */
    public ViewProfileInputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}